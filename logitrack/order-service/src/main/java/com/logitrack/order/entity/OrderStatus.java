package com.logitrack.order.entity;

public enum OrderStatus {
    CRIADO, COLETADO, EM_ROTA, ENTREGUE, CANCELADO;

    /** CRIADO -> COLETADO -> EM_ROTA -> ENTREGUE. O cancelamento só é possível enquanto o pedido está CRIADO. */
    public boolean canTransitionTo(OrderStatus next) {
        return switch (this) {
            case CRIADO -> next == COLETADO || next == CANCELADO;
            case COLETADO -> next == EM_ROTA;
            case EM_ROTA -> next == ENTREGUE;
            case ENTREGUE, CANCELADO -> false;
        };
    }
}
