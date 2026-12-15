package com.kwanzagest.auditoria.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Auditable {

    /** Ação registada (ex.: CREATE_TRANSACTION, UPDATE_ACCOUNT). */
    String action();

    /** Nome da entidade afetada (ex.: Transaction, FinancialAccount). */
    String entityName();
}