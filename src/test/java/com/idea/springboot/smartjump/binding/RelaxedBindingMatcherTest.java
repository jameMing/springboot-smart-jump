package com.idea.springboot.smartjump.binding;

import org.junit.Assert;
import org.junit.Test;

/**
 * @author jame
 * @date 2026/12/07
 * @desc 松弛绑定单元测试
 */
public class RelaxedBindingMatcherTest {

    @Test
    public void segmentsMatchKebabAndCamel() {
        Assert.assertTrue(RelaxedBindingMatcher.segmentsMatch("state-cron", "stateCron"));
        Assert.assertTrue(RelaxedBindingMatcher.segmentsMatch("station-message", "stationMessage"));
    }

    @Test
    public void pathsMatchFullKey() {
        Assert.assertTrue(RelaxedBindingMatcher.pathsMatch(
                "edp.gisp.maintenance.schedule.state-cron",
                "edp.gisp.maintenance.schedule.stateCron"));
    }

    @Test
    public void toKebabCase() {
        Assert.assertEquals("state-cron", RelaxedBindingMatcher.toKebabCase("stateCron"));
    }
}