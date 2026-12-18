package com.pure.api.service;

import com.pure.api.dto.ProductRequest;
import com.pure.api.dto.ProductResponse;
import com.pure.api.exception.BadRequestException;
import com.pure.api.exception.ConflictException;
import com.pure.api.exception.ResourceNotFoundException;
import com.pure.api.model.*;
import com.pure.api.repository.*;
import com.pure.api.util.SlugUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

// Cada fila de productos es una variante, el modelo agrupa filas con el mismo nombre, genero y prenda
@Service
public class ProductService {

    private static final BigDecimal MIN_PRICE = new BigDecimal("0.01");
    private static final int SKU_LENGTH = 50;

    private final ProductRepository productRepository;
    private final GenderRepository genderRepository;
    private final GarmentTypeRepository garmentTypeRepository;
    private final CategoryRepository categoryRepository;
    private final MaterialRepository materialRepository;
    private final ColorRepository colorRepository;
    private final SizeRepository sizeRepository;
    private final CartItemRepository cartItemRepository;
    private final OrderItemRepository orderItemRepository;

    public ProductService(ProductRepository productRepository, GenderRepository genderRepository,
                          GarmentTypeRepository garmentTypeRepository, CategoryRepository categoryRepository,
                          MaterialRepository materialRepository, ColorRepository colorRepository,
                          SizeRepository sizeRepository, CartItemRepository cartItemRepository,
                          OrderItemRepository orderItemRepository) {
        this.productRepository = productRepository;
        this.genderRepository = genderRepository;
        this.garmentTypeRepository = garmentTypeRepository;
        this.categoryRepository = categoryRepository;
        this.materialRepository = materialRepository;
        this.colorRepository = colorRepository;
        this.sizeRepository = sizeRepository;
        this.cartItemRepository = cartItemRepository;
        this.orderItemRepository = orderItemRepository;
    }

    // Modelo con su codigo publico y sus variantes activas
    private record ProductGroup(String code, List<ProductModel> rows) {
    }

    // Catalogos resueltos de una peticion del panel
    private record References(GenderModel gender, GarmentTypeModel garmentType, CategoryModel category,
                              List<MaterialModel> materials, List<ColorModel> colors, List<SizeModel> sizes) {
    }

    // Catalogo publico
    @Transactional(readOnly = true)
    public List<ProductResponse> findAll() {
        return loadGroups().stream()
                .map(group -> ProductResponse.from(group.code(), group.rows()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse findByCode(String code) {
        ProductGroup group = findGroup(code);
        return ProductResponse.from(group.code(), group.rows());
    }

    // Relacion id de variante y codigo del modelo, la usan carrito y pedidos
    @Transactional(readOnly = true)
    public Map<Long, String> codesByVariantId() {
        Map<Long, String> codes = new HashMap<>();
        for (ProductGroup group : loadGroups()) {
            group.rows().forEach(row -> codes.put(row.getId(), group.code()));
        }
        return codes;
    }

    // Alta de un modelo nuevo desde el panel
    @Transactional
    public ProductResponse create(ProductRequest request) {
        References refs = resolve(request);
        String name = request.name().strip();
        List<ProductModel> sameModel = rowsOfModel(refs, name);
        if (sameModel.stream().anyMatch(ProductModel::isActive)) {
            throw new ConflictException("Ya existe un modelo con ese nombre, género y prenda.", "name");
        }
        // Las filas inactivas del mismo modelo se reactivan para no duplicar SKU
        List<ProductModel> saved = applyVariants(sameModel, request, refs, name, null);
        return ProductResponse.from(codeOf(saved), saved);
    }

    // Edicion de un modelo existente
    @Transactional
    public ProductResponse update(String code, ProductRequest request) {
        ProductGroup current = findGroup(code);
        References refs = resolve(request);
        String name = request.name().strip();

        Set<Long> currentIds = new HashSet<>();
        current.rows().forEach(row -> currentIds.add(row.getId()));

        List<ProductModel> target = rowsOfModel(refs, name);
        boolean taken = target.stream().anyMatch(row -> row.isActive() && !currentIds.contains(row.getId()));
        if (taken) {
            throw new ConflictException("Ya existe otro modelo con ese nombre, género y prenda.", "name");
        }

        // Filas reutilizables: las actuales y las inactivas del nombre destino
        List<ProductModel> candidates = new ArrayList<>(current.rows());
        target.stream().filter(row -> !currentIds.contains(row.getId())).forEach(candidates::add);

        BigDecimal currentMin = current.rows().stream().map(ProductModel::getPrice)
                .min(BigDecimal::compareTo).orElse(request.price());
        List<ProductModel> saved = applyVariants(candidates, request, refs, name, currentMin);
        return ProductResponse.from(codeOf(saved), saved);
    }

    // Baja de un modelo completo
    @Transactional
    public void delete(String code) {
        ProductGroup group = findGroup(code);
        retire(group.rows());
    }

    // Crea, actualiza o retira variantes para que coincidan con la peticion
    private List<ProductModel> applyVariants(List<ProductModel> candidates, ProductRequest request,
                                             References refs, String name, BigDecimal currentMin) {
        // Las filas activas tienen prioridad cuando hay duplicados de la misma combinacion
        List<ProductModel> ordered = new ArrayList<>(candidates);
        ordered.sort(Comparator.comparing((ProductModel p) -> !p.isActive()).thenComparing(ProductModel::getId));
        Map<String, ProductModel> byKey = new LinkedHashMap<>();
        ordered.forEach(row -> byKey.putIfAbsent(
                variantKey(row.getMaterial().getId(), row.getColor().getId(), row.getSize().getId()), row));

        BigDecimal delta = currentMin == null ? null : request.price().subtract(currentMin);
        boolean stockForAll = Boolean.TRUE.equals(request.applyStockToAll());
        String description = request.description() == null ? null : request.description().strip();
        String imageUrl = request.imageUrl() == null || request.imageUrl().isBlank() ? null : request.imageUrl().strip();

        Set<String> reservedSkus = new HashSet<>();
        List<ProductModel> result = new ArrayList<>();
        Set<ProductModel> kept = Collections.newSetFromMap(new IdentityHashMap<>());

        for (MaterialModel material : refs.materials()) {
            for (ColorModel color : refs.colors()) {
                for (SizeModel size : refs.sizes()) {
                    ProductModel row = byKey.get(variantKey(material.getId(), color.getId(), size.getId()));
                    boolean reused = row != null && row.isActive();
                    if (row == null) {
                        row = new ProductModel();
                        row.setSku(nextSku(refs, name, color, size, reservedSkus));
                    }
                    row.setName(name);
                    row.setDescription(description);
                    row.setImageUrl(imageUrl);
                    row.setGender(refs.gender());
                    row.setGarmentType(refs.garmentType());
                    row.setCategory(refs.category());
                    row.setMaterial(material);
                    row.setColor(color);
                    row.setSize(size);
                    row.setActive(true);
                    if (reused && delta != null) {
                        // Conserva la diferencia de precio entre variantes
                        BigDecimal price = row.getPrice().add(delta);
                        row.setPrice(price.compareTo(MIN_PRICE) < 0 ? MIN_PRICE : price);
                        if (stockForAll) {
                            row.setStock(request.stock());
                        }
                    } else {
                        row.setPrice(request.price());
                        row.setStock(request.stock());
                    }
                    result.add(row);
                    kept.add(row);
                }
            }
        }

        // Variantes que ya no estan en la peticion
        List<ProductModel> removed = candidates.stream()
                .filter(row -> row.isActive() && !kept.contains(row))
                .toList();
        retire(removed);

        List<ProductModel> saved = new ArrayList<>(productRepository.saveAll(result));
        saved.sort(Comparator.comparing(ProductModel::getId));
        return saved;
    }

    // Borra variantes sin ventas y desactiva las que ya aparecen en pedidos
    private void retire(List<ProductModel> rows) {
        if (rows.isEmpty()) {
            return;
        }
        List<Long> ids = rows.stream().map(ProductModel::getId).toList();
        Set<Long> purchased = new HashSet<>(orderItemRepository.findPurchasedProductIds(ids));
        cartItemRepository.deleteByProducts(ids);

        List<ProductModel> toDelete = new ArrayList<>();
        for (ProductModel row : rows) {
            if (purchased.contains(row.getId())) {
                row.setActive(false);
            } else {
                toDelete.add(row);
            }
        }
        productRepository.deleteAll(toDelete);
    }

    // Valida los catalogos; materiales y colores nuevos se registran al vuelo
    private References resolve(ProductRequest request) {
        GenderModel gender = genderRepository.findById(request.genderId())
                .orElseThrow(() -> new BadRequestException("Género no válido.", "genderId"));
        GarmentTypeModel garmentType = garmentTypeRepository.findById(request.garmentTypeId())
                .orElseThrow(() -> new BadRequestException("Prenda no válida.", "garmentTypeId"));
        CategoryModel category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new BadRequestException("Línea no válida.", "categoryId"));

        List<MaterialModel> materials = new ArrayList<>();
        for (String value : distinct(request.materials())) {
            materials.add(materialRepository.findByNameIgnoreCase(value)
                    .orElseGet(() -> materialRepository.save(new MaterialModel(value, null))));
        }

        List<ColorModel> colors = new ArrayList<>();
        for (String value : distinct(request.colors())) {
            colors.add(colorRepository.findByNameIgnoreCase(value)
                    .orElseGet(() -> colorRepository.save(new ColorModel(value, null))));
        }

        List<SizeModel> sizes = new ArrayList<>();
        for (String value : distinct(request.sizes())) {
            sizes.add(sizeRepository.findByNameIgnoreCase(value)
                    .orElseThrow(() -> new BadRequestException("La talla " + value + " no existe.", "sizes")));
        }
        sizes.sort(Comparator.comparing(SizeModel::getId));

        return new References(gender, garmentType, category, materials, colors, sizes);
    }

    // Quita espacios y repetidos sin distinguir mayusculas
    private List<String> distinct(List<String> values) {
        Map<String, String> unique = new LinkedHashMap<>();
        for (String value : values) {
            String clean = value.strip().replaceAll("\\s+", " ");
            unique.putIfAbsent(clean.toLowerCase(Locale.ROOT), clean);
        }
        return new ArrayList<>(unique.values());
    }

    // Filas del mismo modelo, activas o inactivas
    private List<ProductModel> rowsOfModel(References refs, String name) {
        String key = SlugUtils.slug(name);
        return productRepository
                .findByGenderIdAndGarmentTypeIdOrderByIdAsc(refs.gender().getId(), refs.garmentType().getId())
                .stream()
                .filter(row -> SlugUtils.slug(row.getName()).equals(key))
                .toList();
    }

    // Agrupa las variantes activas y asigna codigos estables por orden de alta
    private List<ProductGroup> loadGroups() {
        Map<String, List<ProductModel>> byModel = new LinkedHashMap<>();
        for (ProductModel row : productRepository.findByActiveTrueOrderByIdAsc()) {
            byModel.computeIfAbsent(modelKey(row), key -> new ArrayList<>()).add(row);
        }
        Set<String> used = new HashSet<>();
        List<ProductGroup> groups = new ArrayList<>();
        for (List<ProductModel> rows : byModel.values()) {
            String base = baseCode(rows.get(0));
            String code = base;
            int suffix = 2;
            while (!used.add(code)) {
                code = base + "-" + suffix++;
            }
            groups.add(new ProductGroup(code, rows));
        }
        return groups;
    }

    private ProductGroup findGroup(String code) {
        String value = code == null ? "" : code.strip().toLowerCase(Locale.ROOT);
        return loadGroups().stream()
                .filter(group -> group.code().equals(value))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("El producto no existe o ya no está disponible."));
    }

    // Codigo del modelo recien guardado segun el agrupado actual
    private String codeOf(List<ProductModel> rows) {
        Long firstId = rows.get(0).getId();
        return loadGroups().stream()
                .filter(group -> group.rows().stream().anyMatch(row -> row.getId().equals(firstId)))
                .map(ProductGroup::code)
                .findFirst()
                .orElse(baseCode(rows.get(0)));
    }

    private String modelKey(ProductModel row) {
        return row.getGender().getId() + "|" + row.getGarmentType().getId() + "|" + SlugUtils.slug(row.getName());
    }

    // Ejemplo: hom-fil-ares
    private String baseCode(ProductModel row) {
        String name = SlugUtils.slug(row.getName(), 60);
        return SlugUtils.prefix(row.getGender().getName()) + "-"
                + SlugUtils.prefix(row.getGarmentType().getName()) + "-"
                + (name.isEmpty() ? "modelo" : name);
    }

    private String variantKey(Long materialId, Long colorId, Long sizeId) {
        return materialId + ":" + colorId + ":" + sizeId;
    }

    // SKU legible y unico, por ejemplo HOM-FIL-ARES-AZUL-MARIN-M
    private String nextSku(References refs, String name, ColorModel color, SizeModel size, Set<String> reserved) {
        String base = String.join("-",
                SlugUtils.prefix(refs.gender().getName()),
                SlugUtils.prefix(refs.garmentType().getName()),
                SlugUtils.slug(name, 20),
                SlugUtils.slug(color.getName(), 10),
                SlugUtils.slug(size.getName(), 5)
        ).replaceAll("-{2,}", "-").toUpperCase(Locale.ROOT);
        base = base.length() > SKU_LENGTH - 4 ? base.substring(0, SKU_LENGTH - 4) : base;

        String sku = base;
        int suffix = 2;
        while (reserved.contains(sku) || productRepository.existsBySku(sku)) {
            sku = base + "-" + suffix++;
        }
        reserved.add(sku);
        return sku;
    }
}
