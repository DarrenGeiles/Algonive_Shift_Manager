package com.shiftmanager.app.repository;

import com.shiftmanager.app.model.Shift;
import com.shiftmanager.app.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ShiftRepository extends JpaRepository<Shift, Long> {
    List<Shift> findByEmployee(User employee);
}