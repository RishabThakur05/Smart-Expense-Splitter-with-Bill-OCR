package com.expensesplitter.service;

import com.expensesplitter.entity.Group;
import com.expensesplitter.entity.User;
import com.expensesplitter.repository.GroupRepository;
import com.expensesplitter.repository.UserRepository;
import com.expensesplitter.dto.GroupCreationDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class GroupService {
    
    @Autowired
    private GroupRepository groupRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public Group createGroup(GroupCreationDto groupDto, User createdBy) {
        Group group = new Group(groupDto.getName(), groupDto.getDescription(), createdBy);
        return groupRepository.save(group);
    }
    
    public Group getGroupById(Long groupId) {
        return groupRepository.findById(groupId)
            .orElseThrow(() -> new RuntimeException("Group not found"));
    }
    
    public List<Group> getUserGroups(Long userId) {
        return groupRepository.findByMembersId(userId);
    }
    
    public void addMemberToGroup(Long groupId, String username, Long currentUserId) {
        Group group = getGroupById(groupId);
        User currentUser = userRepository.findById(currentUserId)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        // Check if current user is a member of the group
        if (!group.isMember(currentUser)) {
            throw new RuntimeException("You are not a member of this group");
        }
        
        User newMember = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Check if user is already a member
        if (group.isMember(newMember)) {
            throw new RuntimeException("User is already a member of this group");
        }
        
        group.addMember(newMember);
        groupRepository.save(group);
    }
    
    public void removeMemberFromGroup(Long groupId, Long memberId, Long currentUserId) {
        Group group = getGroupById(groupId);
        User currentUser = userRepository.findById(currentUserId)
            .orElseThrow(() -> new RuntimeException("Current user not found"));
        
        // Check if current user is the creator or a member
        if (!group.getCreatedBy().getId().equals(currentUserId) && !group.isMember(currentUser)) {
            throw new RuntimeException("You don't have permission to remove members from this group");
        }
        
        User memberToRemove = userRepository.findById(memberId)
            .orElseThrow(() -> new RuntimeException("Member not found"));
        
        // Creator cannot remove themselves
        if (group.getCreatedBy().getId().equals(memberId)) {
            throw new RuntimeException("Creator cannot remove themselves from the group");
        }
        
        group.removeMember(memberToRemove);
        groupRepository.save(group);
    }
    
    public Group updateGroup(Long groupId, GroupCreationDto groupDto, Long currentUserId) {
        Group group = getGroupById(groupId);
        
        // Check if current user is the creator
        if (!group.getCreatedBy().getId().equals(currentUserId)) {
            throw new RuntimeException("Only the creator can update the group");
        }
        
        if (groupDto.getName() != null) {
            group.setName(groupDto.getName());
        }
        
        if (groupDto.getDescription() != null) {
            group.setDescription(groupDto.getDescription());
        }
        
        return groupRepository.save(group);
    }
    
    public void deleteGroup(Long groupId, Long currentUserId) {
        Group group = getGroupById(groupId);
        
        // Check if current user is the creator
        if (!group.getCreatedBy().getId().equals(currentUserId)) {
            throw new RuntimeException("Only the creator can delete the group");
        }
        
        groupRepository.delete(group);
    }
    
    public boolean isUserMemberOfGroup(Long userId, Long groupId) {
        Optional<Group> groupOpt = groupRepository.findById(groupId);
        if (groupOpt.isEmpty()) {
            return false;
        }
        
        Group group = groupOpt.get();
        return group.getMembers().stream()
            .anyMatch(member -> member.getId().equals(userId));
    }
    
    public List<User> getGroupMembers(Long groupId) {
        Group group = getGroupById(groupId);
        return group.getMembers();
    }
}
