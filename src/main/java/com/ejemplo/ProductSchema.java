package com.ejemplo;

import org.infinispan.protostream.GeneratedSchema;
import org.infinispan.protostream.annotations.ProtoSchema;

@ProtoSchema(includeClasses = Product.class)
public interface ProductSchema extends GeneratedSchema  {

    
}
