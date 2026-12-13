/*
 * Copyright © 2026 Knowledge Graphlet / IKE Network
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package network.ike.komet.complexclause;

import dev.ikm.tinkar.common.id.PublicIds;
import dev.ikm.tinkar.common.util.uuid.UuidT5Generator;
import dev.ikm.tinkar.coordinate.stamp.calculator.Latest;
import dev.ikm.tinkar.coordinate.stamp.calculator.StampCalculator;
import dev.ikm.tinkar.entity.EntityHandle;
import dev.ikm.tinkar.entity.EntityService;
import dev.ikm.tinkar.entity.SemanticEntity;
import dev.ikm.tinkar.entity.SemanticEntityVersion;
import dev.ikm.tinkar.entity.graph.DiTreeEntity;
import dev.ikm.tinkar.entity.transaction.StampedWriter;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.State;
import network.ike.komet.complexclause.model.ClauseExpression;
import network.ike.komet.complexclause.terms.ComplexClauseTerms;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Reads and writes the single complex-concept-clause semantic on a concept (the Layer-2 facet),
 * the clause analogue of the EL++ stated/inferred axiom semantics. There is one clause semantic per
 * concept, keyed by a stable single-semantic id so re-authoring updates in place.
 */
public final class ClauseStore {

    private ClauseStore() {
    }

    /**
     * Whether the knowledge base has the clause model: the starter set's pattern for a clause.
     * One built from a starter set older than 2026-12 does not, and keeps no clause.
     *
     * @return {@code true} when a clause can be read and written
     */
    public static boolean available() {
        return ComplexClauseTerms.inKnowledgeBase()
                && EntityHandle.get(ComplexClauseTerms.COMPLEX_CONCEPT_CLAUSE_PATTERN.publicId())
                        .entity().filter(e -> !e.canceled()).isPresent();
    }

    /**
     * Reads the latest complex-concept clause on a concept.
     *
     * @param concept the concept
     * @param stamp   the stamp calculator (a {@code ViewCalculator} works) selecting the version
     * @return the clause expression, or empty if the concept has no clause semantic
     */
    public static Optional<ClauseExpression> readClause(ConceptFacade concept, StampCalculator stamp) {
        if (!available()) {
            return Optional.empty();
        }
        List<SemanticEntity<SemanticEntityVersion>> semantics = EntityService.get().semanticsForComponentOfPattern(
                concept.nid(), ComplexClauseTerms.COMPLEX_CONCEPT_CLAUSE_PATTERN.nid()).toList();
        for (SemanticEntity<SemanticEntityVersion> semantic : semantics) {
            Latest<SemanticEntityVersion> latest = stamp.latest(semantic);
            if (latest.isPresent() && !latest.get().fieldValues().isEmpty()
                    && latest.get().fieldValues().get(0) instanceof DiTreeEntity diTree) {
                return Optional.of(ClauseExpression.from(diTree));
            }
        }
        return Optional.empty();
    }

    /** The stable single-semantic id for a concept's clause semantic. */
    public static UUID clauseSemanticUuid(ConceptFacade concept) {
        return UuidT5Generator.singleSemanticUuid(
                ComplexClauseTerms.COMPLEX_CONCEPT_CLAUSE_PATTERN.publicId(), concept.publicId());
    }

    /**
     * Writes (or updates) the complex-concept clause semantic on a concept.
     *
     * @param concept     the concept the clause constrains
     * @param clauseGraph the built clause graph (from {@code ClauseExpressionBuilder.asDiTree()})
     * @param author      the STAMP author
     * @param module      the STAMP module
     * @param path        the STAMP path
     * @throws IllegalStateException when the knowledge base lacks the clause model ({@link #available()})
     */
    public static void writeClause(ConceptFacade concept, DiTreeEntity clauseGraph,
                                   ConceptFacade author, ConceptFacade module, ConceptFacade path) {
        if (!available()) {
            throw new IllegalStateException("This knowledge base has no clause model: it was built from a"
                    + " starter set that does not have the Complex concept clause pattern.");
        }
        // The clause is about a concept: its nid is minted under the concept pattern if the store
        // does not hold it yet, since the writer refuses a reference of no known kind
        // (IKE-Network/ike-issues#1313).
        EntityService.get().nidForConcept(concept.publicId());
        try (StampedWriter writer = StampedWriter.open("complex-clause-write", State.ACTIVE, author, module, path)) {
            writer.semantic(PublicIds.of(clauseSemanticUuid(concept)),
                    ComplexClauseTerms.COMPLEX_CONCEPT_CLAUSE_PATTERN.publicId(), concept.publicId(), clauseGraph);
            writer.commit();
        }
    }
}
