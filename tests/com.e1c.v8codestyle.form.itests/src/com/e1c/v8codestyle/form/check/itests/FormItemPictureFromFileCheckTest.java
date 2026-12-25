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
package com.e1c.v8codestyle.form.check.itests;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.junit.Before;
import org.junit.Test;

import com._1c.g5.v8.bm.core.IBmObject;
import com._1c.g5.v8.dt.core.platform.IDtProject;
import com._1c.g5.v8.dt.form.model.Form;
import com._1c.g5.v8.dt.form.model.ImageFieldExtInfo;
import com._1c.g5.v8.dt.mcore.PictureDef;
import com._1c.g5.v8.dt.mcore.PictureRef;
import com._1c.g5.v8.dt.validation.marker.Marker;
import com.e1c.g5.v8.dt.testing.check.CheckTestBase;
import com.e1c.v8codestyle.form.check.FormItemPictureFromFileCheck;

/**
 * Tests for {@link FormItemPictureFromFileCheck} check.
 *
 * @author Ivan Sergeev
 */
public class FormItemPictureFromFileCheckTest
    extends CheckTestBase
{
    private static final String CHECK_ID = "form-item-picture-from-file"; //$NON-NLS-1$

    private static final String PROJECT_NAME = "FormItemPictureFromFileCheck"; //$NON-NLS-1$

    private static final String FQN_FORM_WITHOUT_ISSUE = "CommonForm.TestFormWithoutIssue.Form"; //$NON-NLS-1$

    private static final String FQN_FORM_WITH_ISSUE = "CommonForm.TestFormWithIssue.Form"; //$NON-NLS-1$

    private IDtProject dtProject;

    @Before
    public void setUpProject() throws Exception
    {
        dtProject = openProjectAndWaitForValidationFinish(PROJECT_NAME);
        assertNotNull("Project " + PROJECT_NAME + " was not opened", dtProject); //$NON-NLS-1$ //$NON-NLS-2$
    }

    /**
     * Picture of the form item is a reference to the standard picture, that is correct.
     *
     * @throws Exception the exception
     */
    @Test
    public void testPictureRefIsCorrect() throws Exception
    {
        Form form = getForm(FQN_FORM_WITHOUT_ISSUE);
        EObject picture = getImageFieldExtInfo(form).getValuesPicture();
        assertTrue("Expected PictureRef but was " + picture, picture instanceof PictureRef); //$NON-NLS-1$
        assertFalse("Unexpected marker for a picture reference", hasMarker(form, picture));
    }

    /**
     * Picture of the form item is stored in the form itself, i.e. created from a file, that is incorrect.
     *
     * @throws Exception the exception
     */
    @Test
    public void testPictureFromFileIsIncorrect() throws Exception
    {
        Form form = getForm(FQN_FORM_WITH_ISSUE);
        EObject picture = getImageFieldExtInfo(form).getValuesPicture();
        assertTrue("Expected PictureDef but was " + picture, picture instanceof PictureDef); //$NON-NLS-1$
        assertTrue("Expected marker for a picture from file", hasMarker(form, picture));
    }

    private Form getForm(String fqn)
    {
        IBmObject object = getTopObjectByFqn(fqn, dtProject);
        assertTrue("Form not found or has unexpected type: " + fqn, object instanceof Form); //$NON-NLS-1$
        return (Form)object;
    }

    private ImageFieldExtInfo getImageFieldExtInfo(Form form)
    {
        TreeIterator<EObject> contents = form.eAllContents();
        while (contents.hasNext())
        {
            EObject object = contents.next();
            if (object instanceof ImageFieldExtInfo extInfo && extInfo.getValuesPicture() != null)
            {
                return extInfo;
            }
        }
        throw new IllegalStateException("The form has no image field with a values picture"); //$NON-NLS-1$
    }

    private boolean hasMarker(Form form, EObject source)
    {
        Long sourceId = ((IBmObject)source).bmGetId();
        for (Marker marker : markerManager.getNestedMarkers(dtProject.getWorkspaceProject(), form.bmGetId()))
        {
            if (CHECK_ID.equals(getCheckIdFromMarker(marker, dtProject)) && sourceId.equals(marker.getSourceObjectId()))
            {
                return true;
            }
        }
        return false;
    }
}