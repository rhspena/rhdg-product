package com.ejemplo;

import java.util.concurrent.CompletionStage;
import java.util.concurrent.TimeUnit;

import org.infinispan.client.hotrod.RemoteCache;

import io.quarkus.infinispan.client.Remote;
import jakarta.inject.Inject;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;

@Path("/product")
public class ProductResource {

    @Inject
    @Remote("product-cache")
    RemoteCache<String, Product> productCache;

    @POST
    public CompletionStage<String> post(Product product) {
        return productCache.putAsync(product.sku(), product) // , -1, TimeUnit.SECONDS, 120, TimeUnit.SECONDS)
                .thenApply(ignored -> "Product with SKU " + product.sku() + " added to cache")
                .exceptionally(ex -> ex.getMessage());
    }

    @GET
    @Path("/{sku}")
    public CompletionStage<Product> get(String sku) {
        return productCache.getAsync(sku);
    }

    @DELETE
    @Path("/{sku}")
    public CompletionStage<Response> delete(String sku) {
        return productCache.removeAsync(sku)
                .thenApply(removedProduct -> {
                    if (removedProduct != null) {
                        return Response.ok("Product " + sku + " invalidated from cache").build();
                    } else {
                        return Response.status(Response.Status.NOT_FOUND)
                                .entity("Product " + sku + " was not in cache")
                                .build();
                    }
                })
                .exceptionally(ex -> Response.serverError().entity(ex.getMessage()).build());
    }

    @DELETE
    @Path("/clear-all")
    public CompletionStage<Response> clearAll() {
        return productCache.clearAsync()
                .thenApply(unused -> Response.ok("Cache 'products-cache' completely emptied").build())
                .exceptionally(ex -> Response.serverError().entity(ex.getMessage()).build());
    }
}
