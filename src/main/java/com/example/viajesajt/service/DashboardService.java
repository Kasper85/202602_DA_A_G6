package com.example.viajesajt.service;

import com.example.viajesajt.dao.DashboardDAO;
import com.example.viajesajt.dto.DashboardKpiDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final DashboardDAO dashboardDAO;

    public DashboardKpiDTO obtenerResumen() {
        return dashboardDAO.obtenerResumen();
    }
}
