package com.dmart.dmart.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.dmart.dmart.entity.Category;
import com.dmart.dmart.entity.Manufacture;
import com.dmart.dmart.entity.Product;
import com.dmart.dmart.entity.ProductDistribute;
import com.dmart.dmart.repository.CategoryRepository;
import com.dmart.dmart.repository.ManufactureRepository;
import com.dmart.dmart.repository.ProductDistributeRepository;
import com.dmart.dmart.repository.ProductRepository;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final ProductRepository products;
    private final CategoryRepository categories;
    private final ManufactureRepository manufactures;
    private final ProductDistributeRepository distributions;
    private final Path uploadDirectory;

    public CatalogController(ProductRepository products, CategoryRepository categories,
            ManufactureRepository manufactures, ProductDistributeRepository distributions,
            @Value("${dmart.upload-dir:uploads/images}") String uploadDirectory) {
        this.products = products;
        this.categories = categories;
        this.manufactures = manufactures;
        this.distributions = distributions;
        this.uploadDirectory = Path.of(uploadDirectory).toAbsolutePath().normalize();
    }

    @GetMapping("/products")
    public List<Product> listProducts(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String categoryId,
            @RequestParam(required = false) Integer manufactureId,
            @RequestParam(required = false) Long minPrice,
            @RequestParam(required = false) Long maxPrice,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "12") int size) {
        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Phân trang không hợp lệ");
        }
        List<Product> filtered = products.findByAvailableTrue().stream()
                .filter(p -> search == null || search.isBlank()
                        || p.getName().toLowerCase(Locale.ROOT)
                                .contains(search.trim().toLowerCase(Locale.ROOT)))
                .filter(p -> categoryId == null || categoryId.equals(p.getCategoryId()))
                .filter(p -> minPrice == null || p.getPrice() >= minPrice)
                .filter(p -> maxPrice == null || p.getPrice() <= maxPrice)
                .filter(p -> manufactureId == null || distributions.findByProductId(p.getId())
                        .stream().anyMatch(d -> manufactureId.equals(d.getManufactureId())))
                .sorted((a, b) -> b.getCreateDate().compareTo(a.getCreateDate()))
                .toList();
        int from = (int) Math.min((long) page * size, filtered.size());
        return filtered.subList(from, Math.min(from + size, filtered.size()));
    }

    @GetMapping("/products/{id}")
    public Product product(@PathVariable Integer id) {
        return products.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy sản phẩm"));
    }

    @GetMapping("/categories")
    public List<Category> categories() {
        return categories.findAll();
    }

    @GetMapping("/manufactures")
    public List<Manufacture> manufactures() {
        return manufactures.findAll();
    }

    @GetMapping("/admin/products")
    public List<Product> allProducts() {
        return products.findAll();
    }

    @GetMapping("/admin/distributions")
    public List<ProductDistribute> allDistributions() {
        return distributions.findAll();
    }

    @PostMapping("/admin/categories")
    public Category createCategory(@RequestBody Category category) {
        if (category.getId() == null || category.getId().length() != 4
                || category.getName() == null || category.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Mã danh mục phải có 4 ký tự");
        }
        return categories.save(category);
    }

    @PutMapping("/admin/categories/{id}")
    public Category updateCategory(@PathVariable String id, @RequestBody Category input) {
        Category saved = categories.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (input.getName() == null || input.getName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Tên danh mục không hợp lệ");
        }
        saved.setName(input.getName().trim());
        return categories.save(saved);
    }

    @DeleteMapping("/admin/categories/{id}")
    public void deleteCategory(@PathVariable String id) {
        categories.deleteById(id);
    }

    @PostMapping("/admin/manufactures")
    public Manufacture createManufacture(@RequestBody Manufacture manufacture) {
        return manufactures.save(manufacture);
    }

    @PutMapping("/admin/manufactures/{id}")
    public Manufacture updateManufacture(@PathVariable Integer id, @RequestBody Manufacture input) {
        input.setId(id);
        return manufactures.save(input);
    }

    @DeleteMapping("/admin/manufactures/{id}")
    public void deleteManufacture(@PathVariable Integer id) {
        manufactures.deleteById(id);
    }

    @PostMapping("/admin/distributions")
    public ProductDistribute createDistribution(@RequestBody ProductDistribute input) {
        input.setId(null);
        return distributions.save(input);
    }

    @PutMapping("/admin/distributions/{id}")
    public ProductDistribute updateDistribution(@PathVariable Integer id,
            @RequestBody ProductDistribute input) {
        ProductDistribute saved = distributions.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        saved.setManufactureId(input.getManufactureId());
        saved.setProductId(input.getProductId());
        saved.setProductImage(input.getProductImage());
        saved.setDescription(input.getDescription());
        return distributions.save(saved);
    }

    @DeleteMapping("/admin/distributions/{id}")
    public void deleteDistribution(@PathVariable Integer id) {
        distributions.deleteById(id);
    }

    @PostMapping("/admin/products")
    public Product createProduct(@RequestBody Product product) {
        validateProduct(product);
        product.setId(null);
        if (product.getCreateDate() == null) {
            product.setCreateDate(LocalDate.now());
        }
        return products.save(product);
    }

   @PutMapping("/admin/products/{id}")
public Product updateProduct(@PathVariable Integer id, @RequestBody Product input) {
    Product product = products.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    if (input.getImage() == null || input.getImage().isBlank()) {
        input.setImage(product.getImage());
    }
    validateProduct(input);
    product.setName(input.getName());
    product.setPrice(input.getPrice());
    product.setAvailable(input.getAvailable());
    product.setCategoryId(input.getCategoryId());
    product.setImage(input.getImage());
    return products.save(product);
}


    @PostMapping(path = "/admin/products/{id}/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Product uploadProductImage(@PathVariable Integer id,
            @RequestParam("file") MultipartFile file) {
        Product product = products.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        String originalName = file.getOriginalFilename();
        int dot = originalName == null ? -1 : originalName.lastIndexOf('.');
        String extension = dot < 0 ? "" : originalName.substring(dot).toLowerCase(Locale.ROOT);
        if (file.isEmpty() || file.getSize() > 5 * 1024 * 1024
                || !List.of(".jpg", ".jpeg", ".png", ".webp").contains(extension)
                || !hasAllowedImageSignature(file)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Chỉ chấp nhận ảnh JPG, PNG hoặc WebP");
        }
        String filename = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(uploadDirectory);
            try (InputStream input = file.getInputStream()) {
                Files.copy(input, uploadDirectory.resolve(filename),
                        StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Không thể lưu ảnh", ex);
        }
        product.setImage(filename);
        return products.save(product);
    }

   @DeleteMapping("/admin/products/{id}")
public void deleteProduct(@PathVariable Integer id) {
    try {
        products.deleteById(id);
    } catch (DataIntegrityViolationException ex) {
        throw new ResponseStatusException(HttpStatus.CONFLICT,
                "Sản phẩm đã phát sinh đơn hàng nên không thể xóa. Hãy chuyển trạng thái sang Tạm ngừng kinh doanh.");
    }
}


    private void validateProduct(Product product) {
        if (product.getName() == null || product.getName().isBlank()
                || product.getName().length() > 50 || product.getImage() == null
                || product.getImage().isBlank() || product.getImage().length() > 50
                || product.getPrice() == null || product.getPrice() < 0
                || product.getCategoryId() == null
                || !categories.existsById(product.getCategoryId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Thông tin sản phẩm không hợp lệ");
        }
        if (product.getAvailable() == null) {
            product.setAvailable(true);
        }
    }

    private boolean hasAllowedImageSignature(MultipartFile file) {
        try (InputStream input = file.getInputStream()) {
            byte[] header = input.readNBytes(12);
            boolean jpeg = header.length >= 3 && (header[0] & 0xff) == 0xff
                    && (header[1] & 0xff) == 0xd8 && (header[2] & 0xff) == 0xff;
            boolean png = header.length >= 8 && (header[0] & 0xff) == 0x89
                    && header[1] == 'P' && header[2] == 'N' && header[3] == 'G';
            boolean webp = header.length >= 12 && header[0] == 'R' && header[1] == 'I'
                    && header[2] == 'F' && header[3] == 'F' && header[8] == 'W'
                    && header[9] == 'E' && header[10] == 'B' && header[11] == 'P';
            return jpeg || png || webp;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Không thể đọc nội dung ảnh", ex);
        }
    }
}
