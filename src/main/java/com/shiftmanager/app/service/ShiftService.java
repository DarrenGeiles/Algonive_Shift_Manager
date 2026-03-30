package com.shiftmanager.app.service;

import com.shiftmanager.app.model.Shift;
import com.shiftmanager.app.model.User;
import com.shiftmanager.app.repository.ShiftRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShiftService {

    @Autowired
    private ShiftRepository shiftRepository;

    public List<Shift> getAllShifts() {
        return shiftRepository.findAll();
    }

    public List<Shift> getShiftsForEmployee(User employee) {
        return shiftRepository.findByEmployee(employee);
    }

    public void assignShift(Shift shift) {
        shiftRepository.save(shift);
    }

    public void deleteShift(Long id) {
        shiftRepository.deleteById(id);
    }

    public void updateShiftStatus(Long id, String status) {
        Shift shift = shiftRepository.findById(id).orElseThrow();
        shift.setStatus(status);
        shiftRepository.save(shift);
    }

    // NEW: Needed to check shift end times for the early clock-out lock
    public Shift getShiftById(Long id) {
        return shiftRepository.findById(id).orElseThrow();
    }
}