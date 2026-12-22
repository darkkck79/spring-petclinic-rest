/*
 * Copyright 2002-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/**
 * Aggregated visit statistics for a single {@link Owner}.
 */
public record OwnerStats(
    Integer ownerId,
    Long petCount,
    Long visitCount,
    LocalDate firstVisitDate,
    LocalDate lastVisitDate,
    BigDecimal averageVisitsPerPet
) {

    public OwnerStats {
        averageVisitsPerPet = (averageVisitsPerPet == null ? BigDecimal.ZERO : averageVisitsPerPet)
            .setScale(2, RoundingMode.HALF_UP);
    }
}
