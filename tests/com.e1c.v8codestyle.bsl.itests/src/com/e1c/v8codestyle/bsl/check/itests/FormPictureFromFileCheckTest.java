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
package com.e1c.v8codestyle.bsl.check.itests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.InputStream;
import java.util.List;

import org.eclipse.core.resources.IFile;
import org.eclipse.core.resources.IProject;
import org.eclipse.core.resources.IResource;
import org.eclipse.core.resources.ResourcesPlugin;
import org.eclipse.core.runtime.NullProgressMonitor;
import org.eclipse.core.runtime.OperationCanceledException;
import org.eclipse.core.runtime.jobs.Job;
import org.junit.Test;

import com._1c.g5.v8.dt.validation.marker.Marker;
import com._1c.g5.v8.dt.validation.marker.StandardExtraInfo;
import com.e1c.v8codestyle.bsl.check.FormPictureFromFileCheck;

/**
 * Tests for {@link FormPictureFromFileCheck} check.
 *
 * @author Ivan Sergeev
 */
public class FormPictureFromFileCheckTest
    extends AbstractSingleModuleTestBase
{
    private static final String PROJECT_NAME = "CommonForm"; //$NON-NLS-1$

    private static final String COMMON_FORM_FILE_NAME = "/src/CommonForms/Form/Module.bsl"; //$NON-NLS-1$

    private static final String FORM_FILE_NAME = "/src/CommonForms/Form/Form.form"; //$NON-NLS-1$

    private static final String EXTENDED_RESOURCE = FOLDER_RESOURCE + "form-picture-from-file2.bsl"; //$NON-NLS-1$

    private static final String EXTENDED_FORM_RESOURCE = FOLDER_RESOURCE + "form-picture-from-file2.form"; //$NON-NLS-1$

    private static final int COMPLIANT_PROCEDURE_FIRST_LINE = 12;

    public FormPictureFromFileCheckTest()
    {
        super(FormPictureFromFileCheck.class);
    }

    @Override
    protected String getTestConfigurationName()
    {
        return PROJECT_NAME;
    }

    @Override
    protected String getModuleFileName()
    {
        return COMMON_FORM_FILE_NAME;
    }

    /**
     * Picture created from a file name, from binary data and from a stream and assigned
     * to the picture of a form command.
     *
     * @throws Exception the exception
     */
    @Test
    public void testPictureFromFile() throws Exception
    {
        updateModule(FOLDER_RESOURCE + "form-picture-from-file.bsl"); //$NON-NLS-1$

        List<Marker> markers = getModuleMarkers();
        assertEquals(3, markers.size());
        assertEquals(List.of(3, 4, 5), getErrorLines());
    }

    /**
     * Empty picture, picture assigned to a variable and non picture constructors are not reported.
     *
     * @throws Exception the exception
     */
    @Test
    public void testNoPictureFromFile() throws Exception
    {
        updateModule(FOLDER_RESOURCE + "form-picture-from-file-negative.bsl"); //$NON-NLS-1$

        List<Marker> markers = getModuleMarkers();
        assertTrue(markers.isEmpty());
    }

    /**
     * Picture created from a file name and from binary data, assigned to a button, a group and a command,
     * in function style and in operator style, in Russian and in English.
     *
     * @throws Exception the exception
     */
    @Test
    public void testPictureFromFileExtended() throws Exception
    {
        updateExtendedModule();

        assertEquals(List.of(4, 5, 6, 7, 8), getErrorLines());
    }

    /**
     * Operator style constructor {@code Новый Картинка(...)} is reported for a button, a group and a command.
     *
     * @throws Exception the exception
     */
    @Test
    public void testOperatorStyleCreator() throws Exception
    {
        updateExtendedModule();

        List<Integer> errorLines = getErrorLines();
        assertTrue(errorLines.contains(4));
        assertTrue(errorLines.contains(5));
        assertTrue(errorLines.contains(6));
    }

    /**
     * Function style constructor {@code Новый("Картинка", ...)}: the type name is taken from a string literal
     * and can be written in Russian.
     *
     * @throws Exception the exception
     */
    @Test
    public void testFunctionStyleCreator() throws Exception
    {
        updateExtendedModule();

        assertTrue(getErrorLines().contains(7));
    }

    /**
     * Constructor with English names ({@code Items.Print.Picture = New Picture(...)}) is reported.
     *
     * @throws Exception the exception
     */
    @Test
    public void testEnglishNames() throws Exception
    {
        updateExtendedModule();

        assertTrue(getErrorLines().contains(8));
    }

    /**
     * Standard pictures, an empty picture, an item that is not a button or a group, a variable and
     * a structure are not reported.
     *
     * @throws Exception the exception
     */
    @Test
    public void testCompliantProcedureIsNotReported() throws Exception
    {
        updateExtendedModule();

        assertFalse(getErrorLines().stream().anyMatch(line -> line >= COMPLIANT_PROCEDURE_FIRST_LINE));
    }

    /**
     * Replaces the form with the one that has the items used in the extended module,
     * then replaces the module and waits until validation finished.
     *
     * @throws Exception the exception
     */
    private void updateExtendedModule() throws Exception
    {
        updateFormFile(EXTENDED_FORM_RESOURCE);
        updateModule(EXTENDED_RESOURCE);
    }

    private void updateFormFile(String pathToResource) throws Exception
    {
        IProject project = getProject().getWorkspaceProject();
        IFile file = project.getFile(FORM_FILE_NAME);
        try (InputStream in = getClass().getResourceAsStream(pathToResource))
        {
            file.setContents(in, true, true, new NullProgressMonitor());
        }
        project.refreshLocal(IResource.DEPTH_INFINITE, new NullProgressMonitor());
        try
        {
            Job.getJobManager().join(ResourcesPlugin.FAMILY_AUTO_BUILD, null);
            Job.getJobManager().join(ResourcesPlugin.FAMILY_MANUAL_BUILD, null);
        }
        catch (OperationCanceledException | InterruptedException e)
        {
            throw new IllegalStateException("Cannot update file:" + file.toString(), e); //$NON-NLS-1$
        }
        waitForDD(getProject());
    }

    private List<Integer> getErrorLines()
    {
        return getModuleMarkers().stream()
            .map(marker -> marker.getExtraInfo().get(StandardExtraInfo.TEXT_LINE))
            .map(Integer.class::cast)
            .sorted()
            .toList();
    }
}
