package com.sneakylink.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "shoes")
public class Shoe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    @NotBlank
    private String sku;

    @Column(nullable = false, length = 140)
    @NotBlank
    private String name;

    @Column(nullable = false, length = 80)
    @NotBlank
    private String brand;

    @Column(nullable = false, length = 60)
    @NotBlank
    private String category;

    @Column(nullable = false, length = 80)
    @NotBlank
    private String colorway;

    @Column(nullable = false, length = 120)
    @NotBlank
    private String material;

    @Column(name = "min_size", nullable = false)
    @DecimalMin("3.5")
    @DecimalMax("16.0")
    private Double minSize;

    @Column(name = "max_size", nullable = false)
    @DecimalMin("4.0")
    @DecimalMax("18.0")
    private Double maxSize;

    @Column(nullable = false, precision = 10, scale = 2)
    @NotNull
    @DecimalMin("1.00")
    private BigDecimal price;

    @Column(name = "stock_quantity", nullable = false)
    @Min(0)
    private Integer stockQuantity;

    @Column(name = "image_url", nullable = false, length = 600)
    @NotBlank
    private String imageUrl;

    @Column(nullable = false, length = 1000)
    @NotBlank
    private String description;

    @Column(nullable = false)
    private Boolean featured = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "shoe_size_stock", joinColumns = @JoinColumn(name = "shoe_id"))
    @MapKeyColumn(name = "us_size")
    @Column(name = "quantity")
    private Map<String, Integer> sizeInventory = new LinkedHashMap<>();

    @OneToMany(mappedBy = "shoe", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<FeedbackPost> feedbackPosts = new ArrayList<>();

    public Shoe() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getColorway() { return colorway; }
    public void setColorway(String colorway) { this.colorway = colorway; }

    public String getMaterial() { return material; }
    public void setMaterial(String material) { this.material = material; }

    public Double getMinSize() { return minSize; }
    public void setMinSize(Double minSize) { this.minSize = minSize; }

    public Double getMaxSize() { return maxSize; }
    public void setMaxSize(Double maxSize) { this.maxSize = maxSize; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Boolean getFeatured() { return featured; }
    public void setFeatured(Boolean featured) { this.featured = featured; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Map<String, Integer> getSizeInventory() { return sizeInventory; }
    public void setSizeInventory(Map<String, Integer> sizeInventory) { this.sizeInventory = sizeInventory; }

    public List<FeedbackPost> getFeedbackPosts() { return feedbackPosts; }
}
