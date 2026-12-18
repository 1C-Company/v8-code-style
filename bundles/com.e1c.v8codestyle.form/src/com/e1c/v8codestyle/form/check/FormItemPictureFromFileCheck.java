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
package com.e1c.v8codestyle.form.check;

import static com._1c.g5.v8.dt.form.model.FormPackage.Literals.FORM;
import static com._1c.g5.v8.dt.form.model.FormPackage.Literals.FORM_PICTURE;
import static com._1c.g5.v8.dt.mcore.McorePackage.Literals.PICTURE_DEF__GLYPH;
import static com._1c.g5.v8.dt.mcore.McorePackage.Literals.PICTURE_DEF__TRANSPARENT_PIXEL;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.emf.ecore.EStructuralFeature;

import com._1c.g5.v8.dt.mcore.PictureDef;
import com.e1c.g5.v8.dt.check.CheckComplexity;
import com.e1c.g5.v8.dt.check.ICheckParameters;
import com.e1c.g5.v8.dt.check.components.BasicCheck;
import com.e1c.g5.v8.dt.check.settings.IssueSeverity;
import com.e1c.g5.v8.dt.check.settings.IssueType;
import com.e1c.v8codestyle.check.StandardCheckExtension;
import com.e1c.v8codestyle.internal.form.CorePlugin;

/**
 * Checks that pictures of form items and form commands are references to standard pictures or pictures
 * of the configuration (standard 517). A picture stored in the form itself, i.e. a picture set from a
 * file, is reported.
 *
 * @author Ivan Sergeev
 */
public final class FormItemPictureFromFileCheck
    extends BasicCheck<Object>
{
    private static final String CHECK_ID = "form-item-picture-from-file"; //$NON-NLS-1$

    @Override
    public String getCheckId()
    {
        return CHECK_ID;
    }

    @Override
    protected void configureCheck(CheckConfigurer builder)
    {
        builder.title(Messages.FormItemPictureFromFileCheck_title)
            .description(Messages.FormItemPictureFromFileCheck_description)
            .complexity(CheckComplexity.NORMAL)
            .severity(IssueSeverity.MINOR)
            .issueType(IssueType.UI_STYLE)
            .extension(new StandardCheckExtension(517, getCheckId(), CorePlugin.PLUGIN_ID))
            .extension(new SkipBaseFormExtension())
            .topObject(FORM)
            .containment(FORM_PICTURE)
            .features(PICTURE_DEF__GLYPH, PICTURE_DEF__TRANSPARENT_PIXEL);
    }

    @Override
    protected void check(Object object, ResultAcceptor resultAceptor, ICheckParameters parameters,
        IProgressMonitor monitor)
    {
        if (monitor.isCanceled() || !(object instanceof PictureDef picDef))
        {
            return;
        }
        EObject owner = picDef.eContainer();
        if (owner == null)
        {
            return;
        }
        EStructuralFeature feature = picDef.eContainingFeature();
        if (feature != null)
        {
            resultAceptor.addIssue(Messages.FormItemPictureFromFileCheck_issue, owner, feature);
        }
    }
}
