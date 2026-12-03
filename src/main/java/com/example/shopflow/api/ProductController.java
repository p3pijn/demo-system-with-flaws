package com.example.shopflow.api;

import com.example.shopflow.dto.ProductDto;
import com.example.shopflow.service.ProductService;
import com.example.shopflow.util.CommonUtils;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.API_PREFIX + "/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductDto> list(@RequestParam(name = "q", required = false) String q) {
        return CommonUtils.isBlankText(q) ? productService.all() : productService.search(q);
    }

    @GetMapping("/sorted")
    public List<ProductDto> sorted(@RequestParam(defaultValue = "name") String sort,
                                   @RequestParam(defaultValue = "ASC") String dir) {
        return productService.sorted(sort, dir);
    }

    @GetMapping("/cheapest")
    public ProductDto cheapest(@RequestParam String category, @RequestParam Long preferred) {
        return productService.findCheapest(CommonUtils.nullToEmpty(category), preferred);
    }

    @GetMapping("/{id}")
    public ProductDto get(@PathVariable Long id) {
        return productService.get(id);
    }

    @PostMapping
    public ProductDto create(@RequestBody ProductDto dto) {
        dto.setSku(CommonUtils.normalizeSku(dto.getSku()));
        return productService.create(dto);
    }
}
