package com.example.FinanceManagement.service;
import com.example.FinanceManagement.DTO.TransactionRequest;
import com.example.FinanceManagement.DTO.TransactionResponse;
import com.example.FinanceManagement.exception.BadRequestException;
import com.example.FinanceManagement.exception.ResourceNotFoundException;
import com.example.FinanceManagement.model.*;
import com.example.FinanceManagement.repository.AccountRepository;
import com.example.FinanceManagement.repository.CategoryRepository;
import com.example.FinanceManagement.repository.TransactionRepository;
import com.example.FinanceManagement.utils.BeanUtilsHelper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@Service
@Builder
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CategoryRepository categoryRepository;
    private final AccountRepository accountRepository;

    private User getCurrentUser(){
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public String cacheKeyForCurrentUser() {
        return "user_" + getCurrentUser().getId();
    }

    @Cacheable(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public List<Transaction> getTransaction(){
        var user = getCurrentUser();
        return transactionRepository.findByAccountUserId(user.getId());
    }

    public List<Transaction> getTransactionDivided(Integer accountId){
        return transactionRepository.findByAccountId(accountId);
    }

    @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public TransactionResponse createTransaction(TransactionRequest transactionRequest){
        LocalDateTime now = LocalDateTime.now();
        Category category = categoryRepository.findById(transactionRequest.getCategoryId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy label"));
        Account account =accountRepository.findById(transactionRequest.getAccountId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
        if(!checkTransactionSuit(account.getBalance(), transactionRequest.getAmount())){
            throw new BadRequestException("Số tiền giao dịch vượt quá tài khoản");
        }
        Transaction transaction = Transaction.builder()
                .name(transactionRequest.getName())
                        .amount(transactionRequest.getAmount())
                        .note(transactionRequest.getNote())
                        .dateCreate(now)
                                .tag(transactionRequest.getTag())
                                        .category(category)
                                                .account(account)
                                                        .build();


        transactionRepository.save(transaction);
        account.setBalance(account.getBalance() - transactionRequest.getAmount());
        accountRepository.save(account);
        return TransactionResponse.from(transaction);
    }

    @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public TransactionResponse updateTransaction(Integer id, TransactionRequest transactionRequest){
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy giao dịch"));

        BeanUtils.copyProperties(transactionRequest, transaction, BeanUtilsHelper.getNullPropertyNames(transactionRequest));
        Account account = accountRepository.findById(transactionRequest.getAccountId()).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
        if(!checkTransactionSuit(account.getBalance(), transactionRequest.getAmount())){
            throw new BadRequestException("Số tiền giao dịch vượt quá tài khoản");
        }

        Category category = categoryRepository.findById(transactionRequest.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy danh mục"));
        transaction.setCategory(category);

        if (transactionRequest.getAmount() != null)
            transaction.setAmount(transactionRequest.getAmount());

        if (transactionRequest.getNote() != null)
            transaction.setNote(transactionRequest.getNote());

        if (transactionRequest.getTag() != null)
            transaction.setTag(transactionRequest.getTag());

        transactionRepository.save(transaction);
        return TransactionResponse.from(transaction);
    }

    @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public void deleteTransaction(Integer id){
        var transaction = transactionRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy Transaction"));
        transactionRepository.delete(transaction);
    }

    //========================LOGIC APP SERVICE==========================
    public List<Transaction> getThisMonthTransaction(){
        var user = getCurrentUser();
        return transactionRepository.findAllByDateCreate(user.getId());
    }

    public Double getSpendSoFarThisMonth(){
        List<Transaction> thisMonthTransaction = getThisMonthTransaction();
        return thisMonthTransaction.stream()
                .mapToDouble(t -> {
                    if (t.getTag() == Tag.NEGATIVE){
                        return t.getAmount() * -1;
                    }
                    else{
                        return t.getAmount();
                    }
                })
                .sum();
    }

    public boolean checkTransactionSuit(double balance, double amount){
        if (balance < amount){
            return false;
        }
        return true;
    }

    public Map<Integer, Double> getSpendByCategory(){
        List<Transaction> thisMonthTransaction = getThisMonthTransaction();
        return thisMonthTransaction.stream()
                .collect(Collectors.toMap(
                        key -> key.getCategory().getId(),
                        value -> {
                            if(value.getTag() == Tag.NEGATIVE){
                                return value.getAmount() * (-1.0);
                            }
                            else{
                                return value.getAmount();
                            }
                        },
                        (old, news) -> old + news
                ));
    }
}
