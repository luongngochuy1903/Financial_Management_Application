package com.example.FinanceManagement.service;

import com.example.FinanceManagement.DTO.AccountRequest;
import com.example.FinanceManagement.DTO.AccountResponse;
import com.example.FinanceManagement.exception.ResourceNotFoundException;
import com.example.FinanceManagement.exception.UnauthorizedException;
import com.example.FinanceManagement.model.Account;
import com.example.FinanceManagement.model.User;
import com.example.FinanceManagement.repository.AccountRepository;
import lombok.AllArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;

@AllArgsConstructor
@Service
public class AccountService {
    private final AccountRepository accountRepository;

    private User getCurrentUser(){
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    public String cacheKeyForCurrentUser() {
        return "user_" + getCurrentUser().getId();
    }

    @Cacheable(value = "ACCOUNT_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public List<AccountResponse> getAccountList() {
        var user = getCurrentUser();
        var userId = user.getId();

        return accountRepository.findAllByUserId(userId)
                .stream()
                .map(account -> AccountResponse.builder()
                        .username(user.getFirstName() + " " + user.getLastName())
                        .name(account.getName())
                        .accountId(account.getId())
                        .balance(account.getBalance())
                        .build())
                .toList();
    }

    @Caching(evict = {
            @CacheEvict(value = "ACCOUNT_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    })
    public AccountResponse createAccount(AccountRequest request){
        User user = getCurrentUser();
        var account = Account.builder()
                .name(request.getName())
                .balance(0.0)
                .user(user)
                .build();
        accountRepository.save(account);
        return AccountResponse.builder()
                .name(account.getName())
                .accountId(account.getId())
                .username(account.getUser().getFirstName() + " " +account.getUser().getLastName())
                .balance(account.getBalance())
                .build();
    }

    //xóa tài khoản
    @Caching(evict = {
            @CacheEvict(value = "ACCOUNT_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    })
    public void deleteAccount(Integer id){
        User user = getCurrentUser();
        var account = accountRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));
        if (!account.getUser().getId().equals(user.getId())){
            throw new UnauthorizedException("Không có quyền truy cập");
        }
        accountRepository.delete(account);
    }

    //update tài khoản
    @Caching(evict = {
            @CacheEvict(value = "ACCOUNT_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "BUDGET_CACHE", key = "#root.target.cacheKeyForCurrentUser()"),
            @CacheEvict(value = "TRANSACTION_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    })
    public AccountResponse updateAccount(Integer id, AccountRequest request){
        User user = getCurrentUser();

        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản"));

        if (!account.getUser().getId().equals(user.getId())) {
            throw new UnauthorizedException("Không có quyền truy cập");
        }

        account.setName(request.getName());
        account.setBalance(request.getBalance());

        accountRepository.save(account);

        return AccountResponse.builder()
                .name(account.getName())
                .accountId(account.getId())
                .balance(account.getBalance())
                .username(user.getFirstName())
                .build();
    }

    //==================LOGIC STATISTIC===================
    public double getBalance(){
        var user = getCurrentUser();
        List<Account> myAccounts = accountRepository.findAllByUserId(user.getId());
        return myAccounts.stream()
                .mapToDouble(t -> t.getBalance())
                .sum();
    }

}
