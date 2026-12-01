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

import static com._1c.g5.v8.dt.bsl.model.BslPackage.Literals.LOOP_STATEMENT;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import org.eclipse.core.runtime.IProgressMonitor;
import org.eclipse.xtext.EcoreUtil2;

import com._1c.g5.v8.dt.bsl.model.BinaryExpression;
import com._1c.g5.v8.dt.bsl.model.BinaryOperation;
import com._1c.g5.v8.dt.bsl.model.Expression;
import com._1c.g5.v8.dt.bsl.model.LoopStatement;
import com._1c.g5.v8.dt.bsl.model.SimpleStatement;
import com._1c.g5.v8.dt.bsl.model.Statement;
import com._1c.g5.v8.dt.bsl.model.StaticFeatureAccess;
import com._1c.g5.v8.dt.bsl.resource.TypesComputer;
import com._1c.g5.v8.dt.mcore.Environmental;
import com._1c.g5.v8.dt.mcore.TypeItem;
import com._1c.g5.v8.dt.mcore.util.Environments;
import com._1c.g5.v8.dt.platform.IEObjectTypeNames;
import com.e1c.g5.v8.dt.check.CheckComplexity;
import com.e1c.g5.v8.dt.check.ICheckParameters;
import com.e1c.g5.v8.dt.check.components.BasicCheck;
import com.e1c.g5.v8.dt.check.settings.IssueSeverity;
import com.e1c.g5.v8.dt.check.settings.IssueType;
import com.e1c.v8codestyle.bsl.AbstractBlockProcessor;
import com.e1c.v8codestyle.check.StandardCheckExtension;
import com.e1c.v8codestyle.internal.bsl.BslPlugin;
import com.google.inject.Inject;

/**
 * Checks that a string is not accumulated by concatenation in a loop: the parts should be collected
 * in an array and joined with the StrConcat function.
 *
 * @author Artem Samohvalov
 */
public class StringConcatenationInLoopCheck
    extends BasicCheck<Object>
{
    private final TypesComputer typesComputer;

    @Inject
    public StringConcatenationInLoopCheck(TypesComputer typesComputer)
    {
        this.typesComputer = typesComputer;
    }

    @Override
    public String getCheckId()
    {
        return "string-concatenation-in-loop"; //$NON-NLS-1$
    }

    @Override
    protected void configureCheck(CheckConfigurer builder)
    {
        builder.title(Messages.StringConcatenationInLoopCheck_Title)
            .description(Messages.StringConcatenationInLoopCheck_Description)
            .complexity(CheckComplexity.NORMAL)
            .severity(IssueSeverity.MINOR)
            .issueType(IssueType.CODE_STYLE)
            .extension(new StandardCheckExtension(782, getCheckId(), BslPlugin.PLUGIN_ID))
            .module()
            .checkedObjectType(LOOP_STATEMENT);
    }

    @Override
    protected void check(Object object, ResultAcceptor resultAcceptor, ICheckParameters parameters,
        IProgressMonitor monitor)
    {
        LoopStatement loopStatement = (LoopStatement)object;

        BlockProcessor processor = new BlockProcessor(loopStatement.getStatements(), (simple) -> {
            if (EcoreUtil2.getContainerOfType(simple, LoopStatement.class) != loopStatement)
            {
                return false;
            }

            return simple.getLeft() instanceof StaticFeatureAccess variable && variable.getName() != null
                && simple.getRight() instanceof BinaryExpression right
                && isConcatenationWithVariable(right, variable.getName());
        });
        processor.process();

        processor.result
            .forEach(simple -> resultAcceptor.addIssue(Messages.StringConcatenationInLoopCheck_Issue, simple));
    }

    private boolean isConcatenationWithVariable(BinaryExpression binaryExpression, String variableName)
    {
        if (binaryExpression.getOperation() != BinaryOperation.PLUS)
        {
            return false;
        }

        Expression left = binaryExpression.getLeft();
        Expression right = binaryExpression.getRight();

        if (!isString(left) && !isString(right))
        {
            return false;
        }

        return containsVariable(left, variableName) || containsVariable(right, variableName);
    }

    private static boolean containsVariable(Expression expression, String variableName)
    {
        if (expression == null)
        {
            return false;
        }

        if (expression instanceof StaticFeatureAccess featureAccess)
        {
            return variableName.equalsIgnoreCase(featureAccess.getName());
        }
        return EcoreUtil2.getAllContentsOfType(expression, StaticFeatureAccess.class)
            .stream()
            .anyMatch(featureAccess -> variableName.equalsIgnoreCase(featureAccess.getName()));
    }

    private boolean isString(Expression expression)
    {
        Environmental env = EcoreUtil2.getContainerOfType(expression, Environmental.class);
        Environments envs = env == null ? null : env.environments();
        if (envs == null)
        {
            return false;
        }

        List<TypeItem> types = typesComputer.computeTypes(expression, envs);
        return types.stream().anyMatch(type -> IEObjectTypeNames.STRING.equals(type.getName()));
    }

    private static class BlockProcessor
        extends AbstractBlockProcessor
    {
        final Predicate<SimpleStatement> callBack;
        final List<SimpleStatement> result = new ArrayList<>();

        public BlockProcessor(List<Statement> statements, Predicate<SimpleStatement> callBack)
        {
            this.callBack = callBack;
            super(statements);
        }

        @Override
        protected void doProcessInternal(SimpleStatement stat)
        {
            if (callBack.test(stat))
            {
                result.add(stat);
            }
            super.doProcessInternal(stat);
        }
    }
}
