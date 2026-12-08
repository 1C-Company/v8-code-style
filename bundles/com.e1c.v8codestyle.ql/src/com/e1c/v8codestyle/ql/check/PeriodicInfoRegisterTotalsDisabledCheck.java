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

package com.e1c.v8codestyle.ql.check;

import java.text.MessageFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.emf.common.util.TreeIterator;
import org.eclipse.emf.ecore.EObject;
import org.eclipse.xtext.nodemodel.INode;
import org.eclipse.xtext.nodemodel.util.NodeModelUtils;

import com._1c.g5.v8.dt.core.platform.IConfigurationProvider;
import com._1c.g5.v8.dt.metadata.dbview.DbViewElement;
import com._1c.g5.v8.dt.metadata.dbview.DbViewFieldDef;
import com._1c.g5.v8.dt.metadata.dbview.DbViewSelectDef;
import com._1c.g5.v8.dt.metadata.mdclass.CommonAttribute;
import com._1c.g5.v8.dt.metadata.mdclass.CommonAttributeSeparatedDataUse;
import com._1c.g5.v8.dt.metadata.mdclass.Configuration;
import com._1c.g5.v8.dt.metadata.mdclass.InformationRegister;
import com._1c.g5.v8.dt.metadata.mdclass.InformationRegisterAttribute;
import com._1c.g5.v8.dt.metadata.mdclass.InformationRegisterDimension;
import com._1c.g5.v8.dt.ql.model.AbstractQuerySchemaTable;
import com._1c.g5.v8.dt.ql.model.CommonExpression;
import com._1c.g5.v8.dt.ql.model.EmptyExpression;
import com._1c.g5.v8.dt.ql.model.QlPackage;
import com._1c.g5.v8.dt.ql.model.QuerySchemaTable;
import com._1c.g5.v8.dt.ql.model.QuerySchemaTableParameter;
import com._1c.g5.v8.dt.ql.typesystem.services.IDynamicDbViewFieldComputer;
import com.e1c.g5.v8.dt.check.CheckComplexity;
import com.e1c.g5.v8.dt.check.ICheckParameters;
import com.e1c.g5.v8.dt.check.settings.IssueSeverity;
import com.e1c.g5.v8.dt.check.settings.IssueType;
import com.e1c.g5.v8.dt.ql.check.QlBasicDelegateCheck;
import com.e1c.v8codestyle.check.StandardCheckExtension;
import com.e1c.v8codestyle.internal.ql.CorePlugin;
import com.google.inject.Inject;

/**
 * Checks that SliceLast/SliceFirst totals are enabled for periodic information registers
 * 
 * @author Artem Samohvalov
 */
public class PeriodicInfoRegisterTotalsDisabledCheck
    extends QlBasicDelegateCheck
{
    private static final String SLICE_FIRST = "slicefirst"; //$NON-NLS-1$
    private static final String SLICE_FIRST_RU = "срезпервых"; //$NON-NLS-1$
    private static final String SLICE_LAST = "slicelast"; //$NON-NLS-1$
    private static final String SLICE_LAST_RU = "срезпоследних"; //$NON-NLS-1$

    private static final String ATTRIBUTE_NAME = "attribute"; //$NON-NLS-1$
    private static final String DELIMITER = ","; //$NON-NLS-1$
    private static final String DEFAULT_PARAMETERS = ""; //$NON-NLS-1$

    private final IDynamicDbViewFieldComputer dynamicDbViewFieldComputer;
    private final IConfigurationProvider configurationProvider;

    @Inject
    public PeriodicInfoRegisterTotalsDisabledCheck(IDynamicDbViewFieldComputer dynamicDbViewFieldComputer,
        IConfigurationProvider configurationProvider)
    {
        super();
        this.dynamicDbViewFieldComputer = dynamicDbViewFieldComputer;
        this.configurationProvider = configurationProvider;
    }

    @Override
    public String getCheckId()
    {
        return "ql-periodic-info-register-totals-disabled"; //$NON-NLS-1$
    }

    @Override
    protected void configureCheck(CheckConfigurer builder)
    {
        builder.title(Messages.PeriodicInfoRegisterTotalsNotEnabledCheck_Title)
            .description(Messages.PeriodicInfoRegisterTotalsNotEnabledCheck_Description)
            .complexity(CheckComplexity.NORMAL)
            .parameter(ATTRIBUTE_NAME, String.class, DEFAULT_PARAMETERS,
                Messages.PeriodicInfoRegisterTotalsNotEnabledCheck_ParameterTitle)
            .severity(IssueSeverity.MINOR)
            .issueType(IssueType.CODE_STYLE)
            .extension(new StandardCheckExtension(708, getCheckId(), CorePlugin.PLUGIN_ID))
            .delegate(QuerySchemaTable.class);
    }

    @Override
    protected void checkQlObject(EObject object, QueryOwner owner, IQlResultAcceptor resultAceptor,
        ICheckParameters parameters, IProgressMonitor monitor)
    {
        QuerySchemaTable table = (QuerySchemaTable)object;

        if (dynamicDbViewFieldComputer.computeDbView(table.getTable()) instanceof DbViewSelectDef selectDef
            && selectDef.getMdObject() instanceof InformationRegister informationRegister
            && !isSkippedRegister(parameters, informationRegister))
        {
            String name = selectDef.getName().toLowerCase();
            String message = null;

            if ((name.endsWith("." + SLICE_FIRST_RU) || name.endsWith("." + SLICE_FIRST)) //$NON-NLS-1$//$NON-NLS-2$
                && !informationRegister.isEnableTotalsSliceFirst())
            {
                message = MessageFormat.format(Messages.PeriodicInfoRegisterTotalsNotEnabledCheck_IssueSliceFirst,
                    informationRegister.getName());
            }
            else if ((name.endsWith("." + SLICE_LAST_RU) || name.endsWith("." + SLICE_LAST)) //$NON-NLS-1$//$NON-NLS-2$
                && !informationRegister.isEnableTotalsSliceLast())
            {
                message = MessageFormat.format(Messages.PeriodicInfoRegisterTotalsNotEnabledCheck_IssueSliceLast,
                    informationRegister.getName());
            }

            if (message != null && shouldReportIssue(table.getParameters(), informationRegister))
            {
                resultAceptor.addIssue(message, table.getTable(),
                    QlPackage.Literals.ABSTRACT_QUERY_SCHEMA_TABLE__TABLE_NAME);
            }
        }
    }

    private boolean isSkippedRegister(ICheckParameters parameters, InformationRegister informationRegister)
    {
        for (String parameter : parameters.getString(ATTRIBUTE_NAME).split(DELIMITER))
        {
            String trimmed = parameter.trim();
            if (trimmed.equalsIgnoreCase(informationRegister.getName()))
                return true;
        }
        return false;
    }

    private boolean shouldReportIssue(List<QuerySchemaTableParameter> parameters,
        InformationRegister informationRegister)
    {
        QuerySchemaTableParameter period = parameters.size() > 0 ? parameters.get(0) : null;
        QuerySchemaTableParameter filter = parameters.size() > 1 ? parameters.get(1) : null;

        if (isFilledParameter(period))
            return false;

        if (!isFilledParameter(filter))
            return false;

        List<EObject> mdObjects = getMdObjectsFromFilter(filter);
        if (mdObjects.isEmpty())
            return false;

        for (EObject mdObject : mdObjects)
        {
            if (!mdObject.eContainer().equals(informationRegister))
                return false;

            if (mdObject instanceof InformationRegisterDimension)
                continue;

            if (mdObject instanceof InformationRegisterAttribute registerAttribute)
            {
                Optional<CommonAttribute> commonAttribute = getCommonAttribute(registerAttribute);
                if (commonAttribute.isPresent() && commonAttribute.get()
                    .getSeparatedDataUse() == CommonAttributeSeparatedDataUse.INDEPENDENTLY_AND_SIMULTANEOUSLY)
                    continue;
            }
            return false;
        }

        return true;
    }

    private boolean isFilledParameter(QuerySchemaTableParameter parameter)
    {
        if (parameter == null || parameter.getExpression() == null)
            return false;

        if (!(parameter.getExpression().getExpression() instanceof EmptyExpression))
            return true;

        INode node = NodeModelUtils.findActualNodeFor(parameter);
        return node != null && node.getText().indexOf('{') >= 0;
    }

    private List<EObject> getMdObjectsFromFilter(QuerySchemaTableParameter filter)
    {
        if (filter == null || filter.getExpression() == null)
        {
            return List.of();
        }

        List<EObject> objects = new ArrayList<>();
        for (TreeIterator<EObject> it = filter.getExpression().eAllContents(); it.hasNext();)
        {
            EObject child = it.next();
            if (child instanceof AbstractQuerySchemaTable)
                return List.of();

            if (child instanceof CommonExpression expression)
            {
                if (expression.getComputeDbView() instanceof DbViewElement dbViewElement
                    && dbViewElement.getMdObject() != null)
                {
                    objects.add(dbViewElement.getMdObject());
                }
                else if (expression.getItemDbView() instanceof DbViewFieldDef dbViewFieldDef
                    && dbViewFieldDef.getMdObject() != null)
                {
                    objects.add(dbViewFieldDef.getMdObject());
                }
            }
        }
        return objects;
    }

    private Optional<CommonAttribute> getCommonAttribute(InformationRegisterAttribute registerAttribute)
    {
        Configuration configuration = configurationProvider.getConfiguration(registerAttribute);

        for (CommonAttribute attribute : configuration.getCommonAttributes())
        {
            String name = attribute.getName();
            if (name != null && name.equalsIgnoreCase(registerAttribute.getName()))
            {
                return Optional.of(attribute);
            }
        }

        return Optional.empty();
    }
}
