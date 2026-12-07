/*******************************************************************************
 * Copyright (C) 2026, 1C-Soft LLC and others.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 *     1C-Soft LLC - initial API and implementation
 *******************************************************************************/

package com.e1c.v8codestyle.ql.check.itests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Ignore;
import org.junit.Test;

import com.e1c.v8codestyle.ql.check.PeriodicInfoRegisterTotalsDisabledCheck;
import com.e1c.v8codestyle.ql.check.itests.TestingQlResultAcceptor.QueryMarker;

/**
 * The test for {@link PeriodicInfoRegisterTotalsDisabledCheck}
 *
 * @author Artem Samohvalov
 */
public class PeriodicInfoRegisterTotalsDisabledCheckTest
    extends AbstractQueryTestBase
{
    private static final String FOLDER = FOLDER_RESOURCE + "periodic-info-register-totals-disabled/";
    private static final String PROJECT_NAME = "PeriodicInfoRegisterTotalsDisabledCheck";

    public PeriodicInfoRegisterTotalsDisabledCheckTest()
    {
        super(PeriodicInfoRegisterTotalsDisabledCheck.class);
    }

    /**
     * Test no error slice first enabled.
     *
     * @throws Exception the exception
     */
    @Test
    public void testNoErrorSliceFirstEnabled() throws Exception
    {
        loadQueryAndValidate(FOLDER + "slice-first-enabled.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertTrue(markers.isEmpty());
    }

    /**
     * Test no error slice last enabled.
     *
     * @throws Exception the exception
     */
    @Test
    public void testNoErrorSliceLastEnabled() throws Exception
    {
        loadQueryAndValidate(FOLDER + "slice-last-enabled.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertTrue(markers.isEmpty());
    }

    /**
     * Test no error slice last with period disabled.
     *
     * @throws Exception the exception
     */
    @Test
    public void testNoErrorSliceLastWithPeriodDisabled() throws Exception
    {
        loadQueryAndValidate(FOLDER + "slice-last-with-period-disabled.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertTrue(markers.isEmpty());
    }

    /**
     * Test no error slice disabled with dimensionin in filter.
     *
     * @throws Exception the exception
     */
    @Test
    public void testNoErrorSliceDisabledWithDimensioninInFilter() throws Exception
    {
        loadQueryAndValidate(FOLDER + "slice-last-disabled-with-dimension-in-filter.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertTrue(markers.isEmpty());
    }

    /**
     * Test no error slice disabled with common attributes in filter.
     *
     * @throws Exception the exception
     */
    @Ignore
    @Test
    public void testNoErrorSliceDisabledWithCommonAttributesInFilter() throws Exception
    {
        loadQueryAndValidate(FOLDER + "slice-last-disabled-with-common-attribute-in-filter.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertTrue(markers.isEmpty());
    }

    /**
     * Test all parameter cases.
     *
     * @throws Exception the exception
     */
    @Test
    public void testNoErrorAllParameterCases() throws Exception
    {
        loadQueryAndValidate(FOLDER + "all-cases.ql");
        List<QueryMarker> markers = getQueryMarkers();
        System.out.println(markers.stream().map(m -> m.getLineNumber()).toList());
        assertTrue(markers.isEmpty());
    }

    /**
     * Test error slice disabled with common attributes in filter.
     *
     * @throws Exception the exception
     */
    @Ignore
    @Test
    public void testErrorSliceDisabledWithCommonAttributesInFilter() throws Exception
    {
        loadQueryAndValidate(FOLDER + "slice-last-disabled-with-independly-common-attribute-in-filter.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertFalse(markers.isEmpty());
        assertEquals(1, markers.get(0).getLineNumber());
    }

    /**
     * Test error slice last disabled.
     *
     * @throws Exception the exception
     */
    @Test
    public void testErrorSliceLastDisabled() throws Exception
    {
        loadQueryAndValidate(FOLDER + "slice-last-disabled.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertFalse(markers.isEmpty());
        assertEquals(1, markers.get(0).getLineNumber());
    }

    /**
     * Test error slice first disabled.
     *
     * @throws Exception the exception
     */
    @Test
    public void testErrorSliceFirstDisabled() throws Exception
    {
        loadQueryAndValidate(FOLDER + "slice-first-disabled.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertFalse(markers.isEmpty());
        assertEquals(1, markers.get(0).getLineNumber());
    }

    @Override
    protected String getTestConfigurationName()
    {
        return PROJECT_NAME;
    }
}
