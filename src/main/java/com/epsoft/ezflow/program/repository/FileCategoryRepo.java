package com.epsoft.ezflow.program.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.epsoft.ezflow.program.model.FileCategory;

@Repository
public interface FileCategoryRepo extends JpaRepository<FileCategory, Long>{

}
