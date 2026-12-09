package com.idea.springboot.smartjump.util;

import org.junit.Assert;
import org.junit.Test;

import java.util.List;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 占位符解析单元测试
 */
public class PlaceholderParserTest {

    @Test
    public void extractSimpleAndDefault() {
        List<String> keys = PlaceholderParser.extractPropertyKeys("${edp.application.code}");
        Assert.assertEquals(1, keys.size());
        Assert.assertEquals("edp.application.code", keys.get(0));

        keys = PlaceholderParser.extractPropertyKeys("${server.port:8080}");
        Assert.assertEquals("server.port", keys.get(0));
    }
}