package com.sipl.mspvl.dao.service.sp.response;

import java.util.List;

import org.springframework.http.HttpStatus;

import com.sipl.mspvl.dao.service.sp.model.DashboardTransaction;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DashboardTransactionApiResponse {
    private List<DashboardTransaction> dashboardTransactions;
    private HttpStatus status;
    private String message;
    private boolean error;
}
