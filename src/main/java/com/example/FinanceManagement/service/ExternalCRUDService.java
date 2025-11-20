package com.example.FinanceManagement.service;

import com.example.FinanceManagement.DTO.TargetRankDTO;
import com.example.FinanceManagement.exception.ResourceNotFoundException;
import com.example.FinanceManagement.model.Target;
import com.example.FinanceManagement.model.TargetRank;
import com.example.FinanceManagement.model.User;
import com.example.FinanceManagement.repository.TargetRankRepository;
import lombok.AllArgsConstructor;
import lombok.Builder;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@AllArgsConstructor
@Builder
public class ExternalCRUDService {
    private final TargetService targetService;
    private final TargetRankRepository targetRankRepository;

    private User getCurrentUser(){
        return (User) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }


    public String cacheKeyForCurrentUser() {
        return "user_" + getCurrentUser().getId();
    }

    @CacheEvict(value = "TARGETRANK_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public Map<String, Integer> createScheduledTarget(List<Integer> newOrder){
        List<Target> currentTarget = targetService.getTargets();
        if(newOrder.size() != currentTarget.size()){
            return null;
        }
        Map<Integer, Target> targetMap = currentTarget.stream()
                .collect(Collectors.toMap(
                        key -> key.getId(),
                        value -> value
                ));
        Map<String, Integer> result = new HashMap<>();
        for(int i=0; i < newOrder.size(); i++){
            Target target = targetMap.getOrDefault(newOrder.get(i), null);
            TargetRank rank = TargetRank.builder()
                    .user(target.getUser())
                    .target(target)
                    .rankValue(i + 1)
                    .build();

            targetRankRepository.save(rank);
            result.put(target.getCategory().getName(), i+1);
        }
        return result;
    }

    @CacheEvict(value = "TARGETRANK_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public void deleteTargetRank(Integer targetRankId){
        TargetRank rank = targetRankRepository.findById(targetRankId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy TargetRank với id " + targetRankId));
        targetRankRepository.delete(rank);
    }


    public Map<String, Integer> getTargetRank(){
        List<TargetRank> myTargetRank = getAllTargetRank();
        return myTargetRank.stream()
                .collect(Collectors.toMap(
                        key -> key.getTarget().getCategory().getName(),
                        value -> value.getRankValue()
                ));
    }

    @Cacheable(value = "TARGETRANK_CACHE", key = "#root.target.cacheKeyForCurrentUser()")
    public List<TargetRank> getAllTargetRank(){
        var user = getCurrentUser();
        return targetRankRepository.findByUserId(user.getId());
    }
}
