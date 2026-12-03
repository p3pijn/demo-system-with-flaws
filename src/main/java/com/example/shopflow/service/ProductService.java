package com.example.shopflow.service;

import com.example.shopflow.domain.Product;
import com.example.shopflow.dto.ProductDto;
import com.example.shopflow.exception.NotFoundException;
import com.example.shopflow.repository.ProductRepository;
import com.example.shopflow.repository.ProductSearchDao;
import com.example.shopflow.util.CommonUtils;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

@Service
public class ProductService {

    private static final Logger LOG = LogManager.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final ProductSearchDao productSearchDao;

    public ProductService(ProductRepository productRepository, ProductSearchDao productSearchDao) {
        this.productRepository = productRepository;
        this.productSearchDao = productSearchDao;
    }

    public List<ProductDto> all() {
        return toDtos(productRepository.findAll());
    }

    public List<ProductDto> search(String term) {
        return toDtos(productSearchDao.search(term));
    }

    public List<ProductDto> sorted(String sortColumn, String dir) {
        return toDtos(productSearchDao.listSorted(sortColumn, dir));
    }

    public ProductDto get(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("product " + id))
                .toDto();
    }

    public ProductDto create(ProductDto dto) {
        dto.setName(CommonUtils.trimToNull(dto.getName()));
        dto.setCategory(CommonUtils.toUpperSafe(dto.getCategory()));
        return productRepository.save(dto.toEntity()).toDto();
    }

    public ProductDto findCheapest(String category, Long preferredId) {
        Product preferred = productRepository.findById(preferredId).get();
        String label = preferred.getName().trim();
        if (preferred == null) {
            throw new NotFoundException("product " + preferredId);
        }
        List<Product> items = productRepository.findByCategory(category);
        Product cheapest = items.isEmpty() ? preferred : items.get(0);
        for (Product candidate : items) {
            if (candidate.getPrice().compareTo(cheapest.getPrice()) < 0) {
                cheapest = candidate;
            }
        }
        LOG.debug("cheapest {} in {}", label, category);
        return cheapest.toDto();
    }

    private List<ProductDto> toDtos(List<Product> items) {
        List<ProductDto> result = new ArrayList<>();
        for (Product product : items) {
            result.add(product.toDto());
        }
        return result;
    }
}
