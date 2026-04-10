package com.ewms.ailog;

import org.junit.Assert;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

public class RootCauseEngineTest {

    @Test
    public void shouldDetectInventoryShortage() {
        LogAnalyzerService service = new LogAnalyzerService();
        List<String> logs = Arrays.asList(
                "2026-04-10 09:20:00|ERROR|ALLOC|requestId=REQ-11 orderId=ORD-22 insufficient inventory for sku=SKU-9",
                "2026-04-10 09:20:01|INFO|ALLOC|requestId=REQ-11 retry attempted"
        );

        RootCauseResult result = service.analyzeRawLines(logs);

        Assert.assertEquals(RootCauseCategory.INVENTORY_SHORTAGE, result.getCategory());
        Assert.assertTrue(result.getConfidence() >= 80);
        Assert.assertNotNull(result.getRecommendedAction());
    }

    @Test
    public void shouldDetectTimeout() {
        LogAnalyzerService service = new LogAnalyzerService();
        List<String> logs = Arrays.asList(
                "2026-04-10 09:20:00|ERROR|PICK|requestId=REQ-44 orderId=ORD-99 socket timeout while calling conveyor-api"
        );

        RootCauseResult result = service.analyzeRawLines(logs);

        Assert.assertEquals(RootCauseCategory.EXTERNAL_SYSTEM_TIMEOUT, result.getCategory());
    }

    @Test
    public void shouldDetectNegativeBalanceAsOverPick() {
        LogAnalyzerService service = new LogAnalyzerService();
        List<String> logs = Arrays.asList(
                "[wx3] Mar-11 13:42:20 DEBUG [http-nio-7103-exec-4] DellKsAutoPickSOIRule.pick(210) | DellKsAutoPickSOIRule.pick().whseMovDet.soTransHdrId(): 20224304 prodcode 64N96 pickedSoFar: 936.0 balance to be picked: -70.0",
                "[wx3] Mar-11 13:42:20 DEBUG [http-nio-7103-exec-4] InvTransHdrDAOHibernate.read(56) | InvTransHdrDAOHibernate.read(): 20224304"
        );

        RootCauseResult result = service.analyzeRawLines(logs);

        Assert.assertEquals(RootCauseCategory.OVER_PICKED_QUANTITY, result.getCategory());
        Assert.assertTrue(result.getSummary().toLowerCase().contains("over-picked"));
    }

    @Test
    public void shouldDetectInventoryDepletedPattern() {
        LogAnalyzerService service = new LogAnalyzerService();
        List<String> logs = Arrays.asList(
                "[wx3] Mar-11 13:42:20 DEBUG [exec-4] WhseInvHelper.pickOnPansize(812) | WhseInvHelper.pickOnPansize().whseGoods goodsId: 4967219 goodsAvailQty: 0.0 gnrlUomConv convFactor: 72.0",
                "[wx3] Mar-11 13:42:20 DEBUG [exec-4] WhseInvHelper.pickOnPansize(812) | WhseInvHelper.pickOnPansize().whseGoods goodsId: 4967230 goodsAvailQty: 0.0 gnrlUomConv convFactor: 6.0",
                "[wx3] Mar-11 13:42:20 DEBUG [exec-4] WhseInvHelper.pickOnPansize(812) | WhseInvHelper.pickOnPansize().whseGoods goodsId: 4967231 goodsAvailQty: 0.0 gnrlUomConv convFactor: 10.0",
                "[wx3] Mar-11 13:42:20 DEBUG [exec-4] DellKsAutoPickSOIRule.pick(189) | ... pickOnPansize: 64.0"
        );

        RootCauseResult result = service.analyzeRawLines(logs);

        Assert.assertEquals(RootCauseCategory.INVENTORY_DEPLETED, result.getCategory());
    }

    @Test
    public void shouldBuildTopCauseReport() {
        LogAnalyzerService service = new LogAnalyzerService();
        List<String> logs = Arrays.asList(
                "2026-04-10 09:20:00|ERROR|ALLOC|requestId=REQ-90 orderId=ORD-123 insufficient inventory for sku=SKU-9",
                "2026-04-10 09:20:01|ERROR|ALLOC|requestId=REQ-90 orderId=ORD-123 socket timeout while calling conveyor-api"
        );

        LogAnalysisReport report = service.analyzeWithTopCauses(logs, 2);

        Assert.assertEquals("REQ-90", report.getRequestId());
        Assert.assertEquals("ORD-123", report.getOrderId());
        Assert.assertEquals(2, report.getTotalLines());
        Assert.assertEquals(2, report.getAnalyzedLines());
        Assert.assertEquals(2, report.getTopCauses().size());
        Assert.assertTrue(report.getTopCauses().get(0).getConfidence() >= report.getTopCauses().get(1).getConfidence());
    }


    @Test
    public void shouldUseConfigurableInventoryDepletedThreshold() {
        AnalyzerConfig config = new AnalyzerConfig(2, AnalyzerConfig.defaults().getNoiseKeywords());
        LogAnalyzerService service = new LogAnalyzerService(config);
        List<String> logs = Arrays.asList(
                "[wx3] DEBUG | WhseInvHelper.pickOnPansize goodsAvailQty: 0.0",
                "[wx3] DEBUG | WhseInvHelper.pickOnPansize goodsAvailQty: 0.0"
        );

        RootCauseResult result = service.analyzeRawLines(logs);

        Assert.assertEquals(RootCauseCategory.INVENTORY_DEPLETED, result.getCategory());
    }

    @Test
    public void shouldIgnoreUiNavigationNoiseAndKeepSignal() {
        LogAnalyzerService service = new LogAnalyzerService();
        List<String> logs = Arrays.asList(
                "[wx3] Mar-11 13:40:38 DEBUG [http-nio-7103-exec-4] Y3BaseSearchAction.doExecute(50) | mapping path: /ewms/masterSearch/searchHubShortName",
                "[wx3] Mar-11 13:40:38 DEBUG [http-nio-7103-exec-4] Y3BaseSearchAction.doExecute(97) | Y3 BASE SEARCH SAYS EVENT IS.>>>searchHubShortName",
                "2026-04-10 09:20:00|ERROR|ALLOC|requestId=REQ-11 orderId=ORD-22 insufficient inventory for sku=SKU-9"
        );

        LogAnalysisReport report = service.analyzeWithTopCauses(logs, 1);

        Assert.assertEquals(3, report.getTotalLines());
        Assert.assertEquals(1, report.getAnalyzedLines());
        Assert.assertEquals(RootCauseCategory.INVENTORY_SHORTAGE, report.getTopCauses().get(0).getCategory());
    }
}
