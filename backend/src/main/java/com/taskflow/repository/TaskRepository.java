package com.taskflow.repository;

import com.taskflow.entity.Task;
import com.taskflow.entity.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    
    // Find all tasks by user id with pagination
    Page<Task> findByUserId(Long userId, Pageable pageable);
    
    // Find task by id and user id (for security check)
    Optional<Task> findByIdAndUserId(Long id, Long userId);
    
    // Find tasks by status for a specific user
    List<Task> findByUserIdAndStatus(Long userId, TaskStatus status);
    
    // Search tasks by title
    @Query("SELECT t FROM Task t WHERE t.user.id = :userId AND " +
           "LOWER(t.title) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Task> searchByTitle(@Param("userId") Long userId, 
                             @Param("keyword") String keyword, 
                             Pageable pageable);
    
    // Count tasks by status for a user
    Long countByUserIdAndStatus(Long userId, TaskStatus status);
    
    // Get all tasks (admin only)
    @Query("SELECT t FROM Task t JOIN FETCH t.user")
    Page<Task> findAllWithUser(Pageable pageable);
}
