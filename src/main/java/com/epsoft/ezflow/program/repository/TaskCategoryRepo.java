package com.epsoft.ezflow.program.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.TaskCategory;

@Repository
public interface TaskCategoryRepo extends JpaRepository<TaskCategory, Long> {

	

}
