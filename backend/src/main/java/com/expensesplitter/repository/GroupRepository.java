package com.expensesplitter.repository;

import com.expensesplitter.entity.Group;
import com.expensesplitter.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GroupRepository extends JpaRepository<Group, Long> {
    
    List<Group> findByMembersContaining(User user);
    
    @Query("SELECT g FROM Group g JOIN g.members m WHERE m.id = :userId")
    List<Group> findByMembersId(@Param("userId") Long userId);
    
    List<Group> findByCreatedBy(User createdBy);
}

