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
package network.ike.komet.complexclause.terms;

import dev.ikm.tinkar.common.service.PrimitiveData;
import dev.ikm.tinkar.terms.ConceptFacade;
import dev.ikm.tinkar.terms.PatternFacade;
import network.ike.foundation.ike.bindings.IkeConcept;
import network.ike.foundation.ike.bindings.IkePattern;

import java.util.UUID;

/**
 * The terms a complex concept clause is written with: the pattern, its meaning, purpose and field,
 * the meaning of each vertex of a clause's tree, and the keys of the properties a vertex has.
 *
 * <p>Every one is a term of the IKE starter set, named here by what it is in a clause
 * (IKE-Network/ike-issues#1468, row KC3; IKE-Network/ike-issues#1091). The operators are the
 * constructs the starter set already has for the same thing in CQL and ELM, so a clause's And is
 * the concept a CQL {@code and} names. The plugin once made 32 concepts and a pattern of its own
 * for these, in a namespace of its own, and wrote them into a knowledge base when the editor was
 * first used; it writes none now, and a clause kept under those identities is not read.
 */
public final class ComplexClauseTerms {

    private ComplexClauseTerms() {
    }

    /**
     * The namespace the plugin once made its own terms in. No term is made in it now; the tests
     * make their own concepts in it.
     */
    public static final UUID NAMESPACE = UUID.fromString("b9c8a7d6-e5f4-4a3b-8c2d-1e0f9a8b7c6d");

    // ---- Pattern, its meaning, purpose and field -------------------------------------------------

    /** The meaning of the pattern, and of the root vertex of a clause's tree. */
    public static final ConceptFacade COMPLEX_CONCEPT_CLAUSE = IkeConcept.COMPLEX_CONCEPT_CLAUSE;
    /** The purpose of the pattern: to keep a clause as one tree. */
    public static final ConceptFacade CLAUSE_STRUCTURE = IkeConcept.COMPLEX_CONCEPT_CLAUSE_STRUCTURE;
    /** The one field of the pattern: the tree that is the clause. */
    public static final ConceptFacade CLAUSE_TREE = IkeConcept.COMPLEX_CONCEPT_CLAUSE_TREE;
    /** One clause of a complex concept, as one tree; the component it refers to is the concept. */
    public static final PatternFacade COMPLEX_CONCEPT_CLAUSE_PATTERN = IkePattern.COMPLEX_CONCEPT_CLAUSE_PATTERN;

    /** Set once the knowledge base has been seen to have the clause's pattern; it does not lose it. */
    private static volatile boolean patternSeen;

    /**
     * Whether the knowledge base has the clause's terms, asked without giving any of them a nid:
     * it is asked whether it knows the identity of the clause's pattern. One built from a starter
     * set older than 2026-12 does not. Ask this before asking a clause term for its nid in code
     * that runs whether or not a clause is being read or written.
     *
     * @return {@code true} when the knowledge base knows the clause's pattern
     */
    public static boolean inKnowledgeBase() {
        if (patternSeen) {
            return true;
        }
        boolean known = PrimitiveData.get().hasPublicId(COMPLEX_CONCEPT_CLAUSE_PATTERN.publicId());
        if (known) {
            patternSeen = true;
        }
        return known;
    }

    // ---- Connectives: three outcomes, as CQL's ---------------------------------------------------

    public static final ConceptFacade CLAUSE_AND = IkeConcept.PRESENCE_AND;
    public static final ConceptFacade CLAUSE_OR = IkeConcept.PRESENCE_OR;
    public static final ConceptFacade CLAUSE_NOT = IkeConcept.PRESENCE_NOT;

    // ---- Comparisons -----------------------------------------------------------------------------

    public static final ConceptFacade CLAUSE_EQUAL = IkeConcept.EQUAL_TO;
    public static final ConceptFacade CLAUSE_GREATER = IkeConcept.GREATER_THAN;
    public static final ConceptFacade CLAUSE_GREATER_OR_EQUAL = IkeConcept.GREATER_THAN_OR_EQUAL_TO;
    public static final ConceptFacade CLAUSE_LESS = IkeConcept.LESS_THAN;
    public static final ConceptFacade CLAUSE_LESS_OR_EQUAL = IkeConcept.LESS_THAN_OR_EQUAL_TO;

    // ---- Existence and membership ----------------------------------------------------------------

    public static final ConceptFacade CLAUSE_EXISTS = IkeConcept.EXISTENCE;
    /** A concept's membership of a concept set. */
    public static final ConceptFacade CLAUSE_IN = IkeConcept.CONCEPT_SET_MEMBERSHIP;

    // ---- Terminology -----------------------------------------------------------------------------

    /** A fixed concept set, which is what a CQL value set is. */
    public static final ConceptFacade CLAUSE_VALUE_SET_REF = IkeConcept.MEMBER_OF_REFERENCE_SET;
    public static final ConceptFacade CLAUSE_RETRIEVE = IkeConcept.STATEMENT_RETRIEVAL;

    // ---- Navigation ------------------------------------------------------------------------------

    public static final ConceptFacade CLAUSE_PROPERTY = IkeConcept.PROPERTY_ACCESS;

    // ---- Aggregate -------------------------------------------------------------------------------

    public static final ConceptFacade CLAUSE_COUNT = IkeConcept.MEASURE_COUNT;
    public static final ConceptFacade CLAUSE_SUM = IkeConcept.MEASURE_SUM;

    // ---- Ranges ----------------------------------------------------------------------------------

    /**
     * A point within a range, and a range within a range: one construct, where the plugin once
     * had two (In for a point, Included in for a range).
     */
    public static final ConceptFacade CLAUSE_WITHIN = IkeConcept.MEASURE_WITHIN;
    public static final ConceptFacade CLAUSE_OVERLAPS = IkeConcept.MEASURE_OVERLAPS;

    // ---- Literals --------------------------------------------------------------------------------

    public static final ConceptFacade CLAUSE_QUANTITY = IkeConcept.QUANTITY_LITERAL;
    public static final ConceptFacade CLAUSE_INTEGER = IkeConcept.INTEGER_LITERAL;
    public static final ConceptFacade CLAUSE_BOOLEAN = IkeConcept.BOOLEAN_LITERAL;
    public static final ConceptFacade CLAUSE_CODE = IkeConcept.CODE_LITERAL;

    // ---- Vertex property keys --------------------------------------------------------------------

    public static final ConceptFacade OPERAND_VALUE = IkeConcept.COMPLEX_CONCEPT_CLAUSE_OPERAND_VALUE;
    /** The unit of a quantity, written in UCUM. */
    public static final ConceptFacade OPERAND_UNIT = IkeConcept.COMPLEX_CONCEPT_CLAUSE_OPERAND_UNIT;
    public static final ConceptFacade OPERAND_CONCEPT = IkeConcept.COMPLEX_CONCEPT_CLAUSE_OPERAND_CONCEPT;
    public static final ConceptFacade RETRIEVE_PATH = IkeConcept.COMPLEX_CONCEPT_CLAUSE_PATH_OR_ALIAS;
    public static final ConceptFacade SOURCE_LABEL = IkeConcept.COMPLEX_CONCEPT_CLAUSE_SOURCE_LABEL;
    public static final ConceptFacade RESOURCE_TYPE = IkeConcept.COMPLEX_CONCEPT_CLAUSE_RESOURCE_TYPE;
}
