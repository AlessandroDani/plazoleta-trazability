package com.pragma.powerup.infrastructure.out.mongodb.entity;

import lombok.Data;
import nonapi.io.github.classgraph.json.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;

@Document(collection = "trazabilidad")
@Data
public class TraceabilityEntity {

    @Id
    private String id;

    @Field("id_restaurante")
    private Long restaurantId;

    @Field("id_pedido")
    private Long orderId;

    @Field("id_cliente")
    private Long clientId;

    @Field("correo_cliente")
    private String clientEmail;

    @Field("fecha")
    private LocalDateTime date;

    @Field("estado_anterior")
    private String lastStatus;

    @Field("estado_nuevo")
    private String newStatus;

    @Field("id_empleado")
    private Long employeeId;

    @Field("correo_empleado")
    private String employeeEmail;
}
