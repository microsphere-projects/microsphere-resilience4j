/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package io.microsphere.resilience4j.common;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.microsphere.annotation.Nonnull;
import io.microsphere.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;

import static io.microsphere.util.Assert.assertNotNull;
import static java.util.Collections.emptyMap;
import static java.util.Collections.unmodifiableMap;

/**
 * The context of Resilience4j
 *
 * @param <E> the type of Resilience4j's entry, e.g., {@link CircuitBreaker}
 * @author <a href="mailto:mercyblitz@gmail.com">Mercy<a/>
 * @see Resilience4jModule
 * @since 1.0.0
 */
public class Resilience4jContext<E> {

    private static final ThreadLocal<Resilience4jContext> contextHolder = new ThreadLocal<>();

    /**
     * The name of Resilience4j's entry.
     */
    private final String entryName;

    /**
     * The Resilience4j's entry, e.g., {@link CircuitBreaker}.
     */
    @Nonnull
    private final E entry;

    /**
     * The start time of the execution.
     */
    @Nullable
    private Long startTime;

    /**
     * The execution result, if <code>null</code>, it means the execution does not return any value.
     */
    @Nullable
    private Object result;

    /**
     * The optional {@link Throwable} instance, if <code>null</code>, it means the execution is successful.
     */
    @Nullable
    private Throwable failure;

    /**
     * The attributes
     */
    @Nullable
    private Map<String, Object> attributes;

    protected Resilience4jContext(String entryName, E entry) {
        assertNotNull(entryName, "The entry name must not be null.");
        assertNotNull(entry, "The entry must not be null.");
        this.entryName = entryName;
        this.entry = entry;
    }

    /**
     * Get the name of Resilience4j's entry.
     *
     * @return non-null
     */
    public String getEntryName() {
        return entryName;
    }

    /**
     * Get the Resilience4j's entry, e.g., {@link CircuitBreaker}
     *
     * @return the Resilience4j's entry, e.g., {@link CircuitBreaker}
     */
    public E getEntry() {
        return entry;
    }

    /**
     * Set the start time of the execution.
     *
     * @param startTime the start time of the execution
     */
    public Resilience4jContext setStartTime(Long startTime) {
        this.startTime = startTime;
        return this;
    }

    /**
     * Get the start time of the execution.
     *
     * @return <code>null</code> if {@link #setStartTime(Long)} has not been invoked
     */
    @Nullable
    public Long getStartTime() {
        return startTime;
    }

    /**
     * Set the result of the execution.
     *
     * @param result the result of the execution.
     * @return {@link Resilience4jContext}
     */
    public Resilience4jContext setResult(Object result) {
        this.result = result;
        return this;
    }

    /**
     * Get the result of the execution.
     *
     * @return <code>null</code> if the target callback does not return a value or has failed
     */
    @Nullable
    public Object getResult() {
        return result;
    }

    /**
     * Set the failure of the execution.
     *
     * @param failure the failure of the execution
     * @return {@link Resilience4jContext}
     */
    public Resilience4jContext setFailure(Throwable failure) {
        this.failure = failure;
        return this;
    }

    /**
     * Get the failure of the execution.
     *
     * @return <code>null</code> if the target callback executes successfully
     */
    @Nullable
    public Throwable getFailure() {
        return failure;
    }

    /**
     * Set the attribute name and value.
     *
     * @param name  the attribute name
     * @param value the attribute value
     * @return {@link Resilience4jContext}
     */
    public Resilience4jContext setAttribute(String name, Object value) {
        Map<String, Object> attributes = getOrCreateAttributes();
        attributes.put(name, value);
        return this;
    }

    /**
     * Check whether the attribute exists by name.
     *
     * @param name the attribute name
     * @return <code>true</code> if exists, otherwise <code>false</code>
     */
    public boolean hasAttribute(String name) {
        Map<String, Object> attributes = getOrCreateAttributes();
        return attributes.containsKey(name);
    }

    /**
     * Get the attribute value by name.
     *
     * @param name the attribute name
     * @return the attribute value if found, otherwise <code>null</code>
     */
    public <T> T getAttribute(String name) {
        Map<String, Object> attributes = getOrCreateAttributes();
        return (T) attributes.get(name);
    }

    /**
     * Get the attribute value by name.
     *
     * @param name         the attribute name
     * @param defaultValue the default value of attribute
     * @return the attribute value if found, otherwise <code>defaultValue</code>
     */
    public <T> T getAttribute(String name, T defaultValue) {
        Map<String, Object> attributes = getOrCreateAttributes();
        return (T) attributes.getOrDefault(name, defaultValue);
    }

    /**
     * Remove the attribute by name.
     *
     * @param name the attribute name
     * @return the attribute value if removed, otherwise <code>null</code>
     */
    public <T> T removeAttribute(String name) {
        Map<String, Object> attributes = getOrCreateAttributes();
        return (T) attributes.remove(name);
    }

    /**
     * Remove all attributes.
     *
     * @return {@link Resilience4jContext}
     */
    public Resilience4jContext removeAttributes() {
        Map<String, Object> attributes = this.attributes;
        if (attributes != null) {
            attributes.clear();
        }
        return this;
    }

    /**
     * Get the attributes.
     *
     * @return the read-only attributes
     */
    public Map<String, Object> getAttributes() {
        Map<String, Object> attributes = this.attributes;
        if (attributes == null) {
            return emptyMap();
        }
        return unmodifiableMap(attributes);
    }

    protected Map<String, Object> getOrCreateAttributes() {
        Map<String, Object> attributes = this.attributes;
        if (attributes == null) {
            attributes = new HashMap<>();
            this.attributes = attributes;
        }
        return attributes;
    }

    /**
     * Set the current {@link Resilience4jContext} into {@link ThreadLocal}
     */
    public Resilience4jContext<E> withinContext() {
        setContext(this);
        return this;
    }

    @Override
    public String toString() {
        return "Resilience4jContext{" +
                "entryName='" + entryName + '\'' +
                ", entry=" + entry +
                ", startTime=" + startTime +
                ", result=" + result +
                ", failure=" + failure +
                ", attributes=" + attributes +
                '}';
    }

    /**
     * Get the current {@link Resilience4jContext}
     *
     * @return <code>null</code> if there is no {@link Resilience4jContext} associated with the current thread
     */
    @Nullable
    public static Resilience4jContext getContext() {
        return contextHolder.get();
    }

    /**
     * Set the current {@link Resilience4jContext}
     *
     * @param context the {@link Resilience4jContext}, may be <code>null</code>
     */
    public static void setContext(@Nullable Resilience4jContext context) {
        contextHolder.set(context);
    }

    /**
     * Remove and return the current {@link Resilience4jContext}
     *
     * @return <code>null</code> if there is no {@link Resilience4jContext} associated with the current thread
     */
    @Nullable
    public static Resilience4jContext removeContext() {
        Resilience4jContext context = getContext();
        contextHolder.remove();
        return context;
    }

    /**
     * Do something in the current {@link Resilience4jContext}
     *
     * @param contextConsumer the {@link Consumer} of {@link Resilience4jContext}, must not be <code>null</code>
     */
    public static void doInContext(@Nonnull Consumer<Resilience4jContext> contextConsumer) {
        doInContext(contextConsumer, false);
    }

    /**
     * Do something in the current {@link Resilience4jContext}
     *
     * @param contextConsumer the {@link Consumer} of {@link Resilience4jContext}, must not be <code>null</code>
     * @param forRemoval      if <code>true</code>, remove the current {@link Resilience4jContext} after the contextConsumer
     *                        execution.
     */
    public static void doInContext(@Nonnull Consumer<Resilience4jContext> contextConsumer, boolean forRemoval) {
        Resilience4jContext context = forRemoval ? removeContext() : getContext();
        if (context != null) {
            contextConsumer.accept(context);
        }
    }
}
