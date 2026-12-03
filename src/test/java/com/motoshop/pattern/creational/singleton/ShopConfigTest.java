package com.motoshop.pattern.creational.singleton;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Singleton - {@link ShopConfig}.
 */
class ShopConfigTest {

    @Test
    void getInstanceReturnsSameObjectReference() {
        ShopConfig first = ShopConfig.getInstance();
        ShopConfig second = ShopConfig.getInstance();

        assertNotNull(first);
        assertSame(first, second, "Hai lan goi getInstance() phai tra ve cung mot doi tuong");
    }

    @Test
    void getInstanceIsThreadSafeAcrossConcurrentCalls() throws Exception {
        int threadCount = 32;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch readyLatch = new CountDownLatch(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);

        List<Callable<ShopConfig>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                readyLatch.countDown();
                startLatch.await();
                return ShopConfig.getInstance();
            });
        }

        List<Future<ShopConfig>> futures = new ArrayList<>();
        for (Callable<ShopConfig> task : tasks) {
            futures.add(executor.submit(task));
        }

        readyLatch.await();
        startLatch.countDown();

        Set<ShopConfig> distinctInstances = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Future<ShopConfig> future : futures) {
            distinctInstances.add(future.get());
        }
        executor.shutdown();

        assertEquals(1, distinctInstances.size(), "Goi da luong van chi duoc tao dung 1 instance");
        assertSame(ShopConfig.getInstance(), distinctInstances.iterator().next());
    }

    @Test
    void configContainsExpectedRatesAndProvinceLookup() {
        ShopConfig config = ShopConfig.getInstance();

        assertEquals(0, new BigDecimal("0.10").compareTo(config.getVatRate()));
        assertEquals(0, new BigDecimal("0.10").compareTo(config.getDepositPercent()));
        assertEquals(0, new BigDecimal("0.085").compareTo(config.getDefaultInterestRate()));
        assertEquals(0, new BigDecimal("0.05").compareTo(config.getRegistrationFeeRate("HA_NOI")));
        assertEquals(0, new BigDecimal("0.05").compareTo(config.getRegistrationFeeRate("tp_hcm")));
        assertEquals(0, new BigDecimal("0.02").compareTo(config.getRegistrationFeeRate("TINH_KHAC")));
        assertThrows(UnsupportedOperationException.class,
                () -> config.getRegistrationFeeByProvince().put("TEST", BigDecimal.ONE));
    }
}
