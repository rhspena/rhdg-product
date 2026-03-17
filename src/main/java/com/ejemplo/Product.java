package com.ejemplo;

import org.infinispan.protostream.annotations.Proto;

@Proto
public record Product(
    String sku, 
    String name, 
    double price
) { }
