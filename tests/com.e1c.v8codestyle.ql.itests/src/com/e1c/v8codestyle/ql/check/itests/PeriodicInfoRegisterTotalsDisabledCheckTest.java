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
    private static final String PROJECT_NAME = "PeriodicInfoRegisterTotalsDisabledCheck";

    public PeriodicInfoRegisterTotalsDisabledCheckTest()
    {
        super(PeriodicInfoRegisterTotalsDisabledCheck.class);
    }

    /**
     * Test no error
     *
     * @throws Exception the exception
     */
    @Test
    public void testNoError() throws Exception
    {
        loadQueryAndValidate(FOLDER_RESOURCE + "periodic-info-register-totals-disabled-correct.ql");
        List<QueryMarker> markers = getQueryMarkers();
        assertTrue(markers.isEmpty());
    }

    /**
     * Test error
     *
     * @throws Exception the exception
     */
    @Test
    public void testError() throws Exception
    {
        loadQueryAndValidate(FOLDER_RESOURCE + "periodic-info-register-totals-disabled-incorrect.ql");
        List<Integer> markers = getQueryMarkers().stream().map(QueryMarker::getLineNumber).sorted().toList();
        List<Integer> errorLines = List.of(4, 9, 16, 23, 28);
        assertEquals(errorLines, markers);
    }

    /**
     * Test error
     *
     * @throws Exception the exception
     */
    @Ignore
    @Test
    public void testErrorWithSeparator() throws Exception
    {
        loadQueryAndValidate(FOLDER_RESOURCE + "periodic-info-register-totals-disabled-separator.ql");
        List<Integer> markers = getQueryMarkers().stream().map(QueryMarker::getLineNumber).sorted().toList();
        List<Integer> errorLines = List.of(4, 9, 28, 35);
        assertEquals(errorLines, markers);
    }

    @Override
    protected String getTestConfigurationName()
    {
        return PROJECT_NAME;
    }
}
