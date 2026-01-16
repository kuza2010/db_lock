package ru.adanil.dblock.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.adanil.dblock.repository.ContractRepository;
import ru.adanil.dblock.repository.ProcessedContractRepository;

import java.util.List;

@RequiredArgsConstructor
@Slf4j
@Service
public class Processor {

    private final ContractRepository contractRepository;
    private final ProcessedContractRepository processedContractRepository;


    /**
     * 1) Пытаемся локнуть батч с контрактами
     *  1.1) Если батч не локнулся - значит он уже в обработке другой нодой
     *  1.2) Иначе к шагу 2
     * 2) Запускаем 'сложную' логику обработки, по результатам которой бач с контрактами помечается как обработанный.
     */
    @Transactional
    public void process(List<Long> contractIds) {
        List<Long> locked = contractRepository.tryLock(contractIds);

        if (locked.isEmpty()) {
            log.info("Non of ids: {}-{} locked", contractIds.getFirst(), contractIds.getLast());
            return;
        }

        log.info("Ids: {}-{} locked", contractIds.getFirst(), contractIds.getLast());
        try {
            log.info("simulate hard work for 5 seconds...");
            Thread.sleep(5000);
        } catch (InterruptedException e) {
            log.info("sleep error");
        }
        contractIds.iterator().forEachRemaining(this::processContract);
    }

    private void processContract(Long contractId) {
        try {
            processedContractRepository.insert(contractId, "NEW");
        } catch (Exception e) {
            log.error("Oops! Error during contract {} processing", contractId, e);
        }
    }

}
