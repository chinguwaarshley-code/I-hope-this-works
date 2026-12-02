package com.sneakylink.service;

import com.sneakylink.dto.ShoeUpdateRequest;
import com.sneakylink.model.Shoe;
import com.sneakylink.repository.ShoeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.*;

@Service
public class ShoeCatalogService {

    private final ShoeRepository shoeRepository;

    public ShoeCatalogService(ShoeRepository shoeRepository) {
        this.shoeRepository = shoeRepository;
    }

    public List<Shoe> findFilteredShoes(String query, String colorway, String material, String category, Double size) {
        return shoeRepository.searchShoes(
                query == null ? "" : query.trim(),
                colorway == null ? "ALL" : colorway.trim(),
                material == null ? "ALL" : material.trim(),
                category == null ? "ALL" : category.trim(),
                size
        );
    }

    public Shoe getShoeById(Long id) {
        return shoeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shoe model not found: " + id));
    }

    public Map<String, Object> getFilterMetadata() {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("colorways", shoeRepository.findDistinctColorways());
        meta.put("materials", shoeRepository.findDistinctMaterials());
        meta.put("categories", shoeRepository.findDistinctCategories());
        meta.put("sizes", List.of(6.0, 6.5, 7.0, 7.5, 8.0, 8.5, 9.0, 9.5, 10.0, 10.5, 11.0, 11.5, 12.0, 13.0));
        meta.put("totalModels", shoeRepository.count());
        return meta;
    }

    @Transactional
    public Shoe updateShoe(Long id, ShoeUpdateRequest req) {
        Shoe shoe = getShoeById(id);
        shoe.setName(req.name().trim());
        shoe.setBrand(req.brand().trim());
        shoe.setCategory(req.category().trim());
        shoe.setColorway(req.colorway().trim());
        shoe.setMaterial(req.material().trim());
        shoe.setMinSize(req.minSize());
        shoe.setMaxSize(req.maxSize());
        shoe.setPrice(req.price());
        shoe.setStockQuantity(req.stockQuantity());
        shoe.setImageUrl(req.imageUrl().trim());
        shoe.setDescription(req.description().trim());
        if (req.featured() != null) {
            shoe.setFeatured(req.featured());
        }
        syncSizeInventory(shoe);
        return shoeRepository.save(shoe);
    }

    @Transactional
    public Shoe createShoe(ShoeUpdateRequest req) {
        Shoe shoe = new Shoe();
        String generatedSku = "SL-" + (1000 + new Random().nextInt(8999));
        shoe.setSku(generatedSku);
        shoe.setName(req.name().trim());
        shoe.setBrand(req.brand().trim());
        shoe.setCategory(req.category().trim());
        shoe.setColorway(req.colorway().trim());
        shoe.setMaterial(req.material().trim());
        shoe.setMinSize(req.minSize());
        shoe.setMaxSize(req.maxSize());
        shoe.setPrice(req.price());
        shoe.setStockQuantity(req.stockQuantity());
        shoe.setImageUrl(req.imageUrl().trim());
        shoe.setDescription(req.description().trim());
        shoe.setFeatured(Boolean.TRUE.equals(req.featured()));
        syncSizeInventory(shoe);
        return shoeRepository.save(shoe);
    }

    private void syncSizeInventory(Shoe shoe) {
        List<String> sizes = List.of("7.0", "8.0", "9.0", "10.0", "11.0", "12.0");
        Map<String, Integer> map = new LinkedHashMap<>();
        int total = Math.max(0, shoe.getStockQuantity());
        int perBucket = total / sizes.size();
        int remainder = total % sizes.size();
        for (int i = 0; i < sizes.size(); i++) {
            map.put(sizes.get(i), perBucket + (i < remainder ? 1 : 0));
        }
        shoe.setSizeInventory(map);
    }

    @Bean
    CommandLineRunner seedFootwearCatalog() {
        return args -> {
            if (shoeRepository.count() >= 45) {
                return;
            }
            List<Shoe> catalog = buildFortyEightFootwearModels();
            for (Shoe s : catalog) {
                if (shoeRepository.findBySkuIgnoreCase(s.getSku()).isEmpty()) {
                    syncSizeInventory(s);
                    shoeRepository.save(s);
                }
            }
        };
    }

    private List<Shoe> buildFortyEightFootwearModels() {
        String[][] specs = {
            {"SL-1001", "Cobalt Pulse 1 Retro High", "SneakyLink Originals", "High-Top", "Cobalt Blue / Obsidian", "Full-Grain Leather", "7.0", "13.0", "185.00", "24", "true"},
            {"SL-1002", "Midnight Volt Runner 97", "AeroStride", "Running", "Obsidian Black / Electric Blue", "Engineered Mesh", "6.5", "12.5", "160.00", "32", "true"},
            {"SL-1003", "Sapphire Court Low Pro", "CourtLab", "Lifestyle", "Sapphire Blue / Crisp White", "Suede & Leather", "6.0", "13.0", "135.00", "28", "true"},
            {"SL-1004", "Abyssal Carbon Trail GTX", "SummitForge", "Trail", "Abyssal Black / Azure", "Ripstop Nylon & Gore-Tex", "7.5", "13.0", "195.00", "19", "false"},
            {"SL-1005", "Glacier Knit Velocity", "AeroStride", "Running", "Ice Blue / Midnight Navy", "Primeknit", "6.0", "12.0", "150.00", "36", "false"},
            {"SL-1006", "Nocturne Suede Slip-On", "UrbanDrift", "Slip-On", "Jet Black / Royal Blue", "Italian Suede", "7.0", "12.0", "125.00", "22", "false"},
            {"SL-1007", "Hyperion Mid-Cut Dunk", "CourtLab", "Basketball", "Cobalt Blue / Carbon Black", "Tumbled Leather", "7.0", "14.0", "170.00", "27", "true"},
            {"SL-1008", "Stratos Mesh Aero 2.0", "AeroStride", "Running", "Midnight Blue / Cyan", "Breathable Mesh", "6.5", "13.0", "145.00", "40", "false"},
            {"SL-1009", "Obsidian Crest Chelsea Boot", "AtelierSole", "Boots", "Obsidian Black / Slate Blue", "Full-Grain Leather", "7.0", "12.5", "220.00", "15", "false"},
            {"SL-1010", "Voltage Low Skate Vulc", "KickFlip Co.", "Skate", "Electric Blue / Pitch Black", "Heavy Canvas & Suede", "6.0", "12.5", "115.00", "34", "false"},
            {"SL-1011", "Deep Trench Trainer X", "TitanFit", "Training", "Midnight Navy / Electric Blue", "Ballistic Mesh & TPU", "7.0", "13.0", "155.00", "25", "false"},
            {"SL-1012", "Cerulean Cloud Cushion", "AeroStride", "Running", "Cerulean Blue / Obsidian", "Engineered Mesh", "6.0", "12.0", "165.00", "30", "true"},
            {"SL-1013", "Shadow Line Runner 88", "SneakyLink Originals", "Lifestyle", "Obsidian Black / Cobalt Blue", "Suede & Mesh", "7.0", "13.0", "140.00", "29", "false"},
            {"SL-1014", "Polaris High-Top Winterizer", "SummitForge", "Boots", "Cobalt Blue / Charcoal", "Waterproof Nubuck", "7.5", "13.0", "210.00", "17", "false"},
            {"SL-1015", "Metro Knit Racer", "UrbanDrift", "Lifestyle", "Royal Blue / Obsidian", "Flyknit", "6.5", "12.5", "130.00", "31", "false"},
            {"SL-1016", "Eclipse Court Dominance", "CourtLab", "Basketball", "Obsidian Black / Sapphire", "Synthetic Leather & Mesh", "7.0", "14.0", "175.00", "21", "false"},
            {"SL-1017", "Azure Ridge Hiker Mid", "SummitForge", "Trail", "Azure Blue / Pitch Black", "Ripstop Nylon & Suede", "7.0", "13.0", "185.00", "18", "false"},
            {"SL-1018", "Nightfall Deck Mule", "UrbanDrift", "Slip-On", "Pitch Black / Cobalt Blue", "Canvas", "6.0", "12.0", "105.00", "38", "false"},
            {"SL-1019", "Kinetix Nitro Tempo", "AeroStride", "Running", "Cobalt Blue / Electric Blue", "Engineered Mesh", "6.5", "13.0", "170.00", "26", "false"},
            {"SL-1020", "Vanguard Low Leather OG", "SneakyLink Originals", "Lifestyle", "Midnight Navy / White", "Full-Grain Leather", "6.0", "13.0", "145.00", "33", "false"},
            {"SL-1021", "Boreal Storm Boot", "SummitForge", "Boots", "Abyssal Black / Cobalt Blue", "Full-Grain Leather & Gore-Tex", "7.5", "13.0", "235.00", "14", "false"},
            {"SL-1022", "Subzero Skate Pro", "KickFlip Co.", "Skate", "Ice Blue / Obsidian", "Suede", "6.5", "12.5", "120.00", "27", "false"},
            {"SL-1023", "Pulse Force Cross-Trainer", "TitanFit", "Training", "Sapphire Blue / Obsidian", "Engineered Mesh & Leather", "7.0", "13.0", "150.00", "29", "false"},
            {"SL-1024", "Indigo Wave Runner", "AeroStride", "Running", "Indigo Blue / Slate", "Primeknit", "6.0", "12.5", "158.00", "24", "false"},
            {"SL-1025", "Stealth Carbon High-Top", "SneakyLink Originals", "High-Top", "Obsidian Black / Electric Blue", "Ballistic Nylon & Leather", "7.0", "13.5", "190.00", "20", "true"},
            {"SL-1026", "Harbor Suede Loafer Sneaker", "AtelierSole", "Lifestyle", "Midnight Navy / Tan", "Italian Suede", "7.0", "12.5", "180.00", "16", "false"},
            {"SL-1027", "Tidal Surge Court Low", "CourtLab", "Lifestyle", "Cobalt Blue / Ice Blue", "Leather & Suede", "6.0", "13.0", "138.00", "35", "false"},
            {"SL-1028", "Canyon Trek Low GTX", "SummitForge", "Trail", "Obsidian Black / Cobalt Blue", "Ripstop Nylon & Gore-Tex", "7.0", "13.0", "178.00", "22", "false"},
            {"SL-1029", "Zero-G Knit Sprint", "AeroStride", "Running", "Electric Blue / Pitch Black", "Engineered Mesh", "6.5", "12.5", "152.00", "31", "false"},
            {"SL-1030", "Bunker Slip-On Utility", "UrbanDrift", "Slip-On", "Pitch Black / Slate Blue", "Ripstop Nylon", "6.5", "12.5", "112.00", "28", "false"},
            {"SL-1031", "Apex Pivot Basketball Mid", "CourtLab", "Basketball", "Cobalt Blue / Obsidian", "Full-Grain Leather", "7.5", "14.0", "182.00", "19", "false"},
            {"SL-1032", "Nordic Felt-Lined Boot", "AtelierSole", "Boots", "Obsidian Black / Royal Blue", "Waterproof Nubuck", "7.0", "12.5", "225.00", "13", "false"},
            {"SL-1033", "Switchflip Vulc Low", "KickFlip Co.", "Skate", "Cobalt Blue / White", "Heavy Canvas", "6.0", "12.5", "110.00", "37", "false"},
            {"SL-1034", "Ironclad Lift & Run", "TitanFit", "Training", "Pitch Black / Cobalt Blue", "Engineered Mesh & TPU", "7.0", "13.0", "162.00", "25", "false"},
            {"SL-1035", "Horizon Air Mesh 95", "SneakyLink Originals", "Lifestyle", "Sapphire Blue / Obsidian", "Mesh & Suede", "6.5", "13.0", "168.00", "23", "false"},
            {"SL-1036", "Glacier Peak Trail Runner", "SummitForge", "Trail", "Ice Blue / Midnight Navy", "Engineered Mesh & Gore-Tex", "7.0", "13.0", "188.00", "21", "false"},
            {"SL-1037", "Velvet Cobalt Classic", "SneakyLink Originals", "Lifestyle", "Cobalt Blue / Obsidian", "Italian Suede", "6.0", "12.5", "149.00", "26", "false"},
            {"SL-1038", "Turbo Drift Roadster", "AeroStride", "Running", "Obsidian Black / Cyan", "Flyknit", "6.5", "13.0", "164.00", "28", "false"},
            {"SL-1039", "Monolith High-Top Zip", "AtelierSole", "High-Top", "Pitch Black / Cobalt Blue", "Full-Grain Leather", "7.0", "13.0", "215.00", "15", "false"},
            {"SL-1040", "Sidewalk Cruiser Canvas", "UrbanDrift", "Skate", "Midnight Navy / Crisp White", "Heavy Canvas", "6.0", "12.5", "108.00", "39", "false"},
            {"SL-1041", "Volt Strike Indoor Court", "CourtLab", "Basketball", "Electric Blue / Obsidian", "Engineered Mesh & Leather", "7.0", "13.5", "159.00", "24", "false"},
            {"SL-1042", "Timberline Ridge Boot", "SummitForge", "Boots", "Slate Blue / Obsidian", "Full-Grain Leather", "7.5", "13.0", "205.00", "16", "false"},
            {"SL-1043", "Aether Knit Slip-On", "AeroStride", "Slip-On", "Cobalt Blue / Pitch Black", "Primeknit", "6.0", "12.0", "128.00", "32", "false"},
            {"SL-1044", "Pulse Grid Sprint Trainer", "TitanFit", "Training", "Indigo Blue / Electric Blue", "Engineered Mesh", "6.5", "13.0", "146.00", "30", "false"},
            {"SL-1045", "Nightcrawler Suede Low", "KickFlip Co.", "Skate", "Obsidian Black / Cobalt Blue", "Suede", "6.5", "12.5", "124.00", "29", "false"},
            {"SL-1046", "Deep Sea Carbon High", "SneakyLink Originals", "High-Top", "Cobalt Blue / Pitch Black", "Full-Grain Leather & Carbon", "7.0", "13.5", "200.00", "18", "false"},
            {"SL-1047", "Zephyr Breeze Knit", "UrbanDrift", "Lifestyle", "Ice Blue / Slate Blue", "Flyknit", "6.0", "12.5", "132.00", "34", "false"},
            {"SL-1048", "Summit Apex Ultra", "SummitForge", "Trail", "Cobalt Blue / Obsidian", "Ripstop Nylon & Gore-Tex", "7.0", "13.0", "198.00", "20", "false"}
        };

        String[] curatedShoeImages = {
            "https://images.unsplash.com/photo-1542291026-7eec264c27ff?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1606107557195-0e29a4b5b4aa?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1595950653106-6c9ebd614d3a?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1549298916-b41d501d3772?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1560769629-975ec94e6a86?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1525966222134-fcfa99b8ae77?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?auto=format&fit=crop&w=900&q=80",
            "https://images.unsplash.com/photo-1515955656352-a1fa3ffcd111?auto=format&fit=crop&w=900&q=80"
        };

        List<Shoe> list = new ArrayList<>();
        for (int i = 0; i < specs.length; i++) {
            String[] row = specs[i];
            Shoe s = new Shoe();
            s.setSku(row[0]);
            s.setName(row[1]);
            s.setBrand(row[2]);
            s.setCategory(row[3]);
            s.setColorway(row[4]);
            s.setMaterial(row[5]);
            s.setMinSize(Double.parseDouble(row[6]));
            s.setMaxSize(Double.parseDouble(row[7]));
            s.setPrice(new BigDecimal(row[8]));
            s.setStockQuantity(Integer.parseInt(row[9]));
            s.setFeatured(Boolean.parseBoolean(row[10]));
            s.setImageUrl(curatedShoeImages[i % curatedShoeImages.length]);
            s.setDescription(row[1] + " by " + row[2] + " crafted in " + row[5]
                    + " (" + row[4] + "), sized US " + row[6] + "-" + row[7]
                    + " with responsive midsole cushioning for all-day wear.");
            list.add(s);
        }
        return list;
    }
}
