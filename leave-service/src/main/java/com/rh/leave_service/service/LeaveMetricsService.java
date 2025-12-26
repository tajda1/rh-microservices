package com.rh.leave_service.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicInteger;

@Service
public class LeaveMetricsService {

    private final MeterRegistry meterRegistry;
    
    // Compteurs
    private final Counter leaveRequestsCreated;
    private final Counter leaveRequestsApproved;
    private final Counter leaveRequestsRejected;
    private final Counter leaveRequestsDeleted;
    
    // Gauges
    private final AtomicInteger pendingRequests = new AtomicInteger(0);
    private final AtomicInteger approvedRequests = new AtomicInteger(0);
    
    // Timers
    private final Timer leaveRequestProcessingTime;

    public LeaveMetricsService(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        
        // Initialiser les compteurs
        this.leaveRequestsCreated = Counter.builder("leave.requests.created")
                .description("Nombre total de demandes de congé créées")
                .register(meterRegistry);
                
        this.leaveRequestsApproved = Counter.builder("leave.requests.approved")
                .description("Nombre total de demandes de congé approuvées")
                .register(meterRegistry);
                
        this.leaveRequestsRejected = Counter.builder("leave.requests.rejected")
                .description("Nombre total de demandes de congé rejetées")
                .register(meterRegistry);
                
        this.leaveRequestsDeleted = Counter.builder("leave.requests.deleted")
                .description("Nombre total de demandes de congé supprimées")
                .register(meterRegistry);
        
        // Initialiser les gauges
        Gauge.builder("leave.requests.pending", pendingRequests, AtomicInteger::doubleValue)
                .description("Nombre actuel de demandes en attente")
                .register(meterRegistry);
                
        Gauge.builder("leave.requests.approved.current", approvedRequests, AtomicInteger::doubleValue)
                .description("Nombre actuel de demandes approuvées")
                .register(meterRegistry);
        
        // Initialiser les timers
        this.leaveRequestProcessingTime = Timer.builder("leave.request.processing.time")
                .description("Temps de traitement des demandes de congé")
                .register(meterRegistry);
    }

    public void incrementLeaveRequestsCreated() {
        leaveRequestsCreated.increment();
        pendingRequests.incrementAndGet();
    }

    public void incrementLeaveRequestsApproved() {
        leaveRequestsApproved.increment();
        pendingRequests.decrementAndGet();
        approvedRequests.incrementAndGet();
    }

    public void incrementLeaveRequestsRejected() {
        leaveRequestsRejected.increment();
        pendingRequests.decrementAndGet();
    }

    public void incrementLeaveRequestsDeleted() {
        leaveRequestsDeleted.increment();
        pendingRequests.decrementAndGet();
    }

    public Timer.Sample startProcessingTimer() {
        return Timer.start(meterRegistry);
    }

    public void recordProcessingTime(Timer.Sample sample) {
        sample.stop(leaveRequestProcessingTime);
    }

    public void updatePendingRequestsCount(int count) {
        pendingRequests.set(count);
    }

    public void updateApprovedRequestsCount(int count) {
        approvedRequests.set(count);
    }
}