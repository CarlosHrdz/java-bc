package com.carloshrdz.demo.product.application;

import com.carloshrdz.demo.product.api.ProductResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import java.util.Arrays;
import java.util.List;

@Service
public class ProductService {

    private final RestClient restClient;

    public ProductService(RestClient.Builder builder,
                          @Value("${external.fakestore.base-url}") String fakeStoreBaseUrl) {
        this.restClient = builder
                .baseUrl(fakeStoreBaseUrl)
                .build();
    }

    public List<ProductResponse> getAllProducts() {
        try {
            ProductResponse[] products = restClient.get()
                    .uri("/products")
                    .retrieve()
                    .body(ProductResponse[].class);

            if (products == null) {
                return List.of();
            }
            return Arrays.asList(products);
        } catch (RestClientException ex) {
            throw new ExternalProductProviderException("Could not fetch products from external provider", ex);
        }
    }

    public ProductResponse getProductById(Long productId) {
        try {
            return restClient.get()
                    .uri("/products/{id}", productId)
                    .retrieve()
                    .body(ProductResponse.class);
        } catch (RestClientResponseException ex) {
            if (HttpStatus.NOT_FOUND.equals(ex.getStatusCode())) {
                throw new ProductNotFoundException(productId);
            }
            throw new ExternalProductProviderException("Could not fetch product from external provider", ex);
        } catch (RestClientException ex) {
            throw new ExternalProductProviderException("Could not fetch product from external provider", ex);
        }
    }
}
