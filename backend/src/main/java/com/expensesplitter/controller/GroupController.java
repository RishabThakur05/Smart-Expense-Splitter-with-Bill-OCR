package com.expensesplitter.controller;

import com.expensesplitter.entity.Group;
import com.expensesplitter.entity.User;
import com.expensesplitter.service.GroupService;
import com.expensesplitter.service.UserService;
import com.expensesplitter.dto.GroupCreationDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/groups")
@CrossOrigin(origins = "http://localhost:3000")
public class GroupController {
    
    @Autowired
    private GroupService groupService;
    
    @Autowired
    private UserService userService;
    
    @PostMapping
    public ResponseEntity<?> createGroup(
            @RequestHeader("Authorization") String token,
            @RequestBody GroupCreationDto groupDto) {
        try {
            User currentUser = userService.getUserFromToken(token);
            Group group = groupService.createGroup(groupDto, currentUser);
            
            return ResponseEntity.ok(Map.of(
                "message", "Group created successfully",
                "group", Map.of(
                    "id", group.getId(),
                    "name", group.getName(),
                    "description", group.getDescription(),
                    "createdBy", group.getCreatedBy().getId(),
                    "memberCount", group.getMembers().size()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to create group: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping
    public ResponseEntity<?> getUserGroups(@RequestHeader("Authorization") String token) {
        try {
            User currentUser = userService.getUserFromToken(token);
            List<Group> groups = groupService.getUserGroups(currentUser.getId());
            
            List<Map<String, Object>> groupList = groups.stream()
                .map(group -> Map.of(
                    "id", group.getId(),
                    "name", group.getName(),
                    "description", group.getDescription(),
                    "memberCount", group.getMembers().size(),
                    "createdBy", group.getCreatedBy().getId()
                ))
                .toList();
            
            return ResponseEntity.ok(Map.of("groups", groupList));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to get groups: " + e.getMessage()
            ));
        }
    }
    
    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroupDetails(@PathVariable Long groupId) {
        try {
            Group group = groupService.getGroupById(groupId);
            
            List<Map<String, Object>> members = group.getMembers().stream()
                .map(member -> Map.of(
                    "id", member.getId(),
                    "username", member.getUsername(),
                    "firstName", member.getFirstName(),
                    "lastName", member.getLastName(),
                    "profilePicture", member.getProfilePicture()
                ))
                .toList();
            
            return ResponseEntity.ok(Map.of(
                "group", Map.of(
                    "id", group.getId(),
                    "name", group.getName(),
                    "description", group.getDescription(),
                    "createdBy", group.getCreatedBy().getId(),
                    "members", members,
                    "memberCount", group.getMembers().size()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to get group details: " + e.getMessage()
            ));
        }
    }
    
    @PostMapping("/{groupId}/members")
    public ResponseEntity<?> addMemberToGroup(
            @PathVariable Long groupId,
            @RequestHeader("Authorization") String token,
            @RequestBody Map<String, String> request) {
        try {
            User currentUser = userService.getUserFromToken(token);
            String memberUsername = request.get("username");
            
            groupService.addMemberToGroup(groupId, memberUsername, currentUser.getId());
            
            return ResponseEntity.ok(Map.of(
                "message", "Member added to group successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to add member: " + e.getMessage()
            ));
        }
    }
    
    @DeleteMapping("/{groupId}/members/{memberId}")
    public ResponseEntity<?> removeMemberFromGroup(
            @PathVariable Long groupId,
            @PathVariable Long memberId,
            @RequestHeader("Authorization") String token) {
        try {
            User currentUser = userService.getUserFromToken(token);
            groupService.removeMemberFromGroup(groupId, memberId, currentUser.getId());
            
            return ResponseEntity.ok(Map.of(
                "message", "Member removed from group successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to remove member: " + e.getMessage()
            ));
        }
    }
    
    @PutMapping("/{groupId}")
    public ResponseEntity<?> updateGroup(
            @PathVariable Long groupId,
            @RequestHeader("Authorization") String token,
            @RequestBody GroupCreationDto groupDto) {
        try {
            User currentUser = userService.getUserFromToken(token);
            Group updatedGroup = groupService.updateGroup(groupId, groupDto, currentUser.getId());
            
            return ResponseEntity.ok(Map.of(
                "message", "Group updated successfully",
                "group", Map.of(
                    "id", updatedGroup.getId(),
                    "name", updatedGroup.getName(),
                    "description", updatedGroup.getDescription()
                )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to update group: " + e.getMessage()
            ));
        }
    }
    
    @DeleteMapping("/{groupId}")
    public ResponseEntity<?> deleteGroup(
            @PathVariable Long groupId,
            @RequestHeader("Authorization") String token) {
        try {
            User currentUser = userService.getUserFromToken(token);
            groupService.deleteGroup(groupId, currentUser.getId());
            
            return ResponseEntity.ok(Map.of(
                "message", "Group deleted successfully"
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                "error", "Failed to delete group: " + e.getMessage()
            ));
        }
    }
}
