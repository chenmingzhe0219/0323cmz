package com.ruoyi.common.core.config.databind;

import com.alibaba.fastjson2.JSONObject;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;

import java.io.IOException;

/**
 * Copyright (c) 2023, Knowdee
 * All rights reserved.
 *
 * @author qiupt@knowdee.com
 * @description jackson后端string转json对象传递给前端
 * @date 2023/08/09 18:33
 **/
public class StringToJsonSerializer extends JsonSerializer<String> {

    @Override
    public void serialize(String str, JsonGenerator jsonGenerator, SerializerProvider serializerProvider) throws IOException {
        if (null == str) {
            jsonGenerator.writeObject(null);
            return;
        }
        try {
            jsonGenerator.writeObject(JSONObject.parseObject(str));
        } catch (Exception e) {
            e.printStackTrace();
            jsonGenerator.writeObject(null);
        }
    }
}
