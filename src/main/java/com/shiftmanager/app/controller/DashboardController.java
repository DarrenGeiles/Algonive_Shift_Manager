package com.shiftmanager.app.controller;

import com.shiftmanager.app.model.Shift;
import com.shiftmanager.app.model.User;
import com.shiftmanager.app.service.NotificationService;
import com.shiftmanager.app.service.ShiftService;
import com.shiftmanager.app.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Controller
public class DashboardController {

    @Autowired
    private UserService userService;

    @Autowired
    private ShiftService shiftService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/admin/dashboard")
    public String adminDashboard(Principal principal, Model model) {
        User currentUser = userService.findByUsername(principal.getName());
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("allShifts", shiftService.getAllShifts());
        model.addAttribute("currentTime", LocalDateTime.now()); 
        return "admin-dashboard";
    }

    @PostMapping("/admin/assign-shift")
    public String assignShift(@ModelAttribute("shift") Shift shift) {
        LocalDateTime now = LocalDateTime.now();

        if (shift.getStartTime().isBefore(now)) {
            return "redirect:/admin/dashboard?errorPast";
        }
        
        int minutes = shift.getStartTime().getMinute();
        if (minutes != 0 && minutes != 30) {
            return "redirect:/admin/dashboard?errorTimeFormat";
        }

        long hours = Duration.between(shift.getStartTime(), shift.getEndTime()).toHours();
        if (hours > 9) {
            return "redirect:/admin/dashboard?errorDuration"; 
        }

        shift.setStatus("PENDING");
        shiftService.assignShift(shift);
        
        // --- NEW: Detailed Notification Formatting ---
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");
        String detailedMessage = String.format("New shift on %s from %s to %s", 
                shift.getStartTime().format(dateFormatter), 
                shift.getStartTime().format(timeFormatter), 
                shift.getEndTime().format(timeFormatter));
                
        notificationService.createNotification(shift.getEmployee(), detailedMessage);
        
        return "redirect:/admin/dashboard?success";
    }

    @PostMapping("/admin/assign-weekly-shift")
    public String assignWeeklyShift(@RequestParam("employeeId") Long employeeId,
                                    @RequestParam("weekStartDate") String weekStartDateStr,
                                    HttpServletRequest request) {
        
        LocalDate selectedDate = LocalDate.parse(weekStartDateStr);
        LocalDate weekStart = selectedDate.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));
        
        User employee = new User();
        employee.setId(employeeId);
        LocalDateTime now = LocalDateTime.now();

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("MMM dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("hh:mm a");

        for (int i = 0; i < 7; i++) {
            String isWorking = request.getParameter("working_" + i);
            
            if ("true".equals(isWorking)) {
                String startTimeStr = request.getParameter("start_" + i);
                String endTimeStr = request.getParameter("end_" + i);
                
                LocalDateTime start = LocalDateTime.of(weekStart.plusDays(i), LocalTime.parse(startTimeStr));
                LocalDateTime end = LocalDateTime.of(weekStart.plusDays(i), LocalTime.parse(endTimeStr));
                
                if (end.isBefore(start) || end.equals(start)) {
                    end = end.plusDays(1);
                }
                
                if (start.isBefore(now)) {
                    return "redirect:/admin/dashboard?errorPastWeekly";
                }

                if (start.getMinute() != 0 && start.getMinute() != 30) {
                    return "redirect:/admin/dashboard?errorTimeFormat";
                }

                if (Duration.between(start, end).toHours() > 9) {
                    return "redirect:/admin/dashboard?errorDuration";
                }
                
                Shift shift = new Shift();
                shift.setEmployee(employee);
                shift.setStartTime(start);
                shift.setEndTime(end);
                shift.setStatus("PENDING");
                
                shiftService.assignShift(shift);
                
                // --- NEW: Detailed Notification Formatting ---
                String detailedMessage = String.format("New shift on %s from %s to %s", 
                        start.format(dateFormatter), 
                        start.format(timeFormatter), 
                        end.format(timeFormatter));
                        
                notificationService.createNotification(employee, detailedMessage);
            }
        }
        return "redirect:/admin/dashboard?success";
    }

    @PostMapping("/admin/delete-shift")
    public String deleteShift(@RequestParam("shiftId") Long shiftId) {
        shiftService.deleteShift(shiftId);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/delete-employee")
    public String deleteEmployee(@RequestParam("userId") Long userId) {
        userService.deleteUser(userId);
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/employee/dashboard")
    public String employeeDashboard(Principal principal, Model model) {
        User user = userService.findByUsername(principal.getName());
        model.addAttribute("shifts", shiftService.getShiftsForEmployee(user));
        model.addAttribute("notifications", notificationService.getUnreadNotificationsForUser(user));
        model.addAttribute("currentTime", LocalDateTime.now()); 
        return "employee-dashboard";
    }

    @PostMapping("/shift/complete")
    public String completeShift(@RequestParam("shiftId") Long shiftId, Principal principal) {
        User user = userService.findByUsername(principal.getName());
        Shift shift = shiftService.getShiftById(shiftId);
        
        if (shift.getEndTime().isAfter(LocalDateTime.now())) {
            return "redirect:/" + (user.getRole().equals("ADMIN") ? "admin" : "employee") + "/dashboard?errorNotFinished";
        }

        shiftService.updateShiftStatus(shiftId, "COMPLETED");
        
        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/admin/dashboard?completed=true";
        } else {
            return "redirect:/employee/dashboard?completed=true";
        }
    }

    @PostMapping("/employee/notification/read")
    public String markNotificationRead(@RequestParam("notificationId") Long notificationId) {
        notificationService.markAsRead(notificationId);
        return "redirect:/employee/dashboard";
    }

    @GetMapping("/profile")
    public String viewProfile(Principal principal, Model model) {
        User currentUser = userService.findByUsername(principal.getName()); 
        model.addAttribute("user", currentUser);
        return "profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@ModelAttribute User updatedData, Principal principal) {
        User existingUser = userService.findByUsername(principal.getName());
        existingUser.setEmail(updatedData.getEmail());
        existingUser.setPhoneNumber(updatedData.getPhoneNumber());
        existingUser.setAddress(updatedData.getAddress());
        userService.saveUser(existingUser);
        return "redirect:/profile?updated";
    }

    @GetMapping("/dashboard")
    public String defaultDashboardRedirect(Principal principal) {
        if (principal == null) return "redirect:/login"; 
        User user = userService.findByUsername(principal.getName());
        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/admin/dashboard";
        } else {
            return "redirect:/employee/dashboard";
        }
    }
}