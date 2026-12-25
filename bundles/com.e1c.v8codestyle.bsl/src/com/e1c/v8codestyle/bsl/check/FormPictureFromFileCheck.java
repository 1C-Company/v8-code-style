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
package com.e1c.v8codestyle.bsl.check;

import static com._1c.g5.v8.dt.bsl.model.BslPackage.Literals.FUNCTION_STYLE_CREATOR;
import static com._1c.g5.v8.dt.bsl.model.BslPackage.Literals.OPERATOR_STYLE_CREATOR;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.EcoreUtil2;

import com._1c.g5.v8.dt.bsl.model.DynamicFeatureAccess;
import com._1c.g5.v8.dt.bsl.model.FeatureAccess;
import com._1c.g5.v8.dt.bsl.model.FeatureEntry;
import com._1c.g5.v8.dt.bsl.model.FunctionStyleCreator;
import com._1c.g5.v8.dt.bsl.model.Module;
import com._1c.g5.v8.dt.bsl.model.ModuleType;
import com._1c.g5.v8.dt.bsl.model.OperatorStyleCreator;
import com._1c.g5.v8.dt.bsl.model.SimpleStatement;
import com._1c.g5.v8.dt.bsl.model.StaticFeatureAccess;
import com._1c.g5.v8.dt.bsl.model.StringLiteral;
import com._1c.g5.v8.dt.bsl.resource.DynamicFeatureAccessComputer;
import com._1c.g5.v8.dt.bsl.resource.TypesComputer;
import com._1c.g5.v8.dt.form.model.FormPackage;
import com._1c.g5.v8.dt.mcore.DerivedProperty;
import com._1c.g5.v8.dt.mcore.Type;
import com._1c.g5.v8.dt.mcore.TypeItem;
import com._1c.g5.v8.dt.mcore.util.Environments;
import com._1c.g5.v8.dt.mcore.util.McoreUtil;
import com.e1c.g5.v8.dt.check.CheckComplexity;
import com.e1c.g5.v8.dt.check.ICheckParameters;
import com.e1c.g5.v8.dt.check.components.BasicCheck;
import com.e1c.g5.v8.dt.check.settings.IssueSeverity;
import com.e1c.g5.v8.dt.check.settings.IssueType;
import com.e1c.v8codestyle.check.StandardCheckExtension;
import com.e1c.v8codestyle.internal.bsl.BslPlugin;
import com.google.inject.Inject;

/**
 * Checks that a form module does not create pictures from a file, binary data or a stream (standard 517):
 * {@code Новый Картинка(<file name | binary data | stream>, ...)}. Only standard pictures and pictures
 * of the configuration are allowed in forms. A constructor call without parameters creates an empty
 * picture and is not reported.
 *
 * @author Ivan Sergeev
 */
public final class FormPictureFromFileCheck
    extends BasicCheck<Object>
{
    private static final String CHECK_ID = "form-picture-from-file"; //$NON-NLS-1$

    private static final String PICTURE_TYPE_NAME = "Picture"; //$NON-NLS-1$

    private static final Set<String> PICTURE_TYPE_LITERALS;

    private static final Set<String> PICTURE_PROPERTIES;

    private static final Set<String> COMMANDS_ROOTS;

    static
    {
        Set<String> names = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        names.add("Картинка"); //$NON-NLS-1$
        names.add(PICTURE_TYPE_NAME);
        PICTURE_TYPE_LITERALS = Collections.unmodifiableSet(names);

        Set<String> properties = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        properties.add("Картинка"); //$NON-NLS-1$
        properties.add(PICTURE_TYPE_NAME);
        PICTURE_PROPERTIES = Collections.unmodifiableSet(properties);

        Set<String> commands = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        commands.add("Команды"); //$NON-NLS-1$
        commands.add("Commands"); //$NON-NLS-1$
        COMMANDS_ROOTS = Collections.unmodifiableSet(commands);
    }

    private final TypesComputer typesComputer;

    private final DynamicFeatureAccessComputer dynamicFeatureAccessComputer;

    @Inject
    public FormPictureFromFileCheck(TypesComputer typesComputer,
        DynamicFeatureAccessComputer dynamicFeatureAccessComputer)
    {
        super();
        this.typesComputer = typesComputer;
        this.dynamicFeatureAccessComputer = dynamicFeatureAccessComputer;
    }

    @Override
    public String getCheckId()
    {
        return CHECK_ID;
    }

    @Override
    protected void configureCheck(CheckConfigurer builder)
    {
        builder.title(Messages.FormPictureFromFileCheck_Title)
            .description(Messages.FormPictureFromFileCheck_Description)
            .complexity(CheckComplexity.NORMAL)
            .severity(IssueSeverity.MINOR)
            .issueType(IssueType.UI_STYLE)
            .extension(new StandardCheckExtension(517, getCheckId(), BslPlugin.PLUGIN_ID))
            .extension(ModuleTypeFilter.onlyTypes(ModuleType.FORM_MODULE))
            .module()
            .checkedObjectType(OPERATOR_STYLE_CREATOR)
            .checkedObjectType(FUNCTION_STYLE_CREATOR);
    }

    @Override
    protected void check(Object object, ResultAcceptor resultAceptor, ICheckParameters parameters,
        IProgressMonitor monitor)
    {
        if (monitor.isCanceled())
        {
            return;
        }

        if (object instanceof OperatorStyleCreator creator)
        {
            Type type = creator.getType();
            if (type != null && !creator.getParams().isEmpty()
                && PICTURE_TYPE_NAME.equalsIgnoreCase(McoreUtil.getTypeName(type))
                && isAssignedToFormPicture(creator))
            {
                resultAceptor.addIssue(Messages.FormPictureFromFileCheck_Issue, object);
            }
        }
        else if (object instanceof FunctionStyleCreator creator && isPictureCreator(creator)
            && isAssignedToFormPicture(creator))
        {
            resultAceptor.addIssue(Messages.FormPictureFromFileCheck_Issue, object);
        }
    }

    private boolean isPictureCreator(FunctionStyleCreator creator)
    {
        if (creator.getParamsExpression() == null
            || !(creator.getTypeNameExpression() instanceof StringLiteral literal))
        {
            return false;
        }
        List<String> lines = literal.lines(true);
        return lines.size() == 1 && PICTURE_TYPE_LITERALS.contains(lines.get(0));
    }

    private boolean isAssignedToFormPicture(EObject creator)
    {
        if (!(creator.eContainer() instanceof SimpleStatement statement) || statement.getRight() != creator
            || !(statement.getLeft() instanceof DynamicFeatureAccess left)
            || !(left.getSource() instanceof FeatureAccess source))
        {
            return false;
        }

        if (isFormCommandPicture(left, source))
        {
            return true;
        }

        Module module = EcoreUtil2.getContainerOfType(creator, Module.class);
        if (module == null)
        {
            return false;
        }
        Environments environments = module.environments();

        List<TypeItem> leftTypes = typesComputer.computeTypes(left, environments);
        if (leftTypes.stream()
            .noneMatch(type -> type instanceof Type t && PICTURE_TYPE_NAME.equals(McoreUtil.getTypeName(t))))
        {
            return false;
        }

        List<FeatureEntry> resolved = dynamicFeatureAccessComputer.resolveObject(source, environments);
        for (FeatureEntry entry : resolved)
        {
            if (entry.getFeature() instanceof DerivedProperty property && property.getSource() != null
                && property.getSource().eClass().getEPackage() == FormPackage.eINSTANCE)
            {
                return true;
            }
        }
        return false;
    }

    private boolean isFormCommandPicture(DynamicFeatureAccess left, FeatureAccess source)
    {
        return left.getName() != null && PICTURE_PROPERTIES.contains(left.getName())
            && source instanceof DynamicFeatureAccess command && command.getSource() instanceof StaticFeatureAccess root
            && root.getName() != null && COMMANDS_ROOTS.contains(root.getName());
    }
}