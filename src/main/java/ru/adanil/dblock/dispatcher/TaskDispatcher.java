package ru.adanil.dblock.dispatcher;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import ru.adanil.dblock.repository.ContractRepository;
import ru.adanil.dblock.service.Processor;
import ru.adanil.dblock.util.ListUtils;

import java.util.Iterator;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

@Slf4j
@Component
@RequiredArgsConstructor
public class TaskDispatcher {

    private final Processor processor;
    private final ContractRepository contractRepository;
    private final ThreadPoolExecutor executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(1);


    @Scheduled(fixedDelay = 900_000, initialDelay = 5000, timeUnit = TimeUnit.MILLISECONDS)
    void doTask() {
        if (executor.getActiveCount() == 0) {
            executor.submit(this::doTaskInternal);
        } else {
            log.warn("Already dispatched...");
        }
    }


    /**
     * 1) Выбираем все контракты для обработки
     * 2) Слайсим контракты по бачам размером 50
     * 3) запускаем обработку бача {@code processor.process(contracts);}
     */
    private void doTaskInternal() {
        log.info("Task dispatcher is running...");

        List<Long> ids = contractRepository.getContractIds();
        if (ids.isEmpty()) {
            log.info("Dispatching finished: there is no data to handle!");
            return;
        }

        List<List<Long>> partitioned = ListUtils.partition(ids, 50);
        Iterator<List<Long>> iterator = partitioned.iterator();

        log.info("Found {} records to process", ids.size());
        iterator.forEachRemaining(contracts -> {
            log.info("Start batch processing for ids: {} - {}", contracts.getFirst(), contracts.getLast());
            processor.process(contracts);
        });
    }

}
