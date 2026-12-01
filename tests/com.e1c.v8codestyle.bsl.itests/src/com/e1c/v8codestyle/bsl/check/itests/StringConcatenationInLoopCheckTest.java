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

import org.junit.Test;

import com.e1c.v8codestyle.bsl.check.StringConcatenationInLoopCheck;

/**
 * The test for {@link StringConcatenationInLoopCheck}
 * 
 * @author Artem Samohvalov
 */
public class StringConcatenationInLoopCheckTest
    extends AbstractInlineSingleModuleTestBase
{
    public StringConcatenationInLoopCheckTest()
    {
        super(StringConcatenationInLoopCheck.class);
    }

    @Test
    public void testErrorConcatWithSameVariable() throws Exception
    {
        String bsl = """
            Str = "Some";
            While True Do
                Str = Str + "Some"; // error
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testErrorConcatWithSameVariableInSubLoop() throws Exception
    {
        String bsl = """
            Str = "Some";
            While True Do
                While True Do
                    Str = Str + "Some"; // error
                EndDo;
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testErrorConcatWithVariableOnRight() throws Exception
    {
        String bsl = """
            Str = "Some";
            While True Do
                Str = "Some" + Str; // error
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testErrorConcatInForEach() throws Exception
    {
        String bsl = """
            Str = "";
            For Each TableRow In New ValueTable Do
                Str = Str + TableRow.Description; // error
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testErrorConcatInNestedIf() throws Exception
    {
        String bsl = """
            Str = "";
            While True Do
                If True Then
                    Str = Str + "a"; // error
                EndIf;
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorAssignmentWithoutConcat() throws Exception
    {
        String bsl = """
            Str = "Some";
            While True Do
                Str = "Other";
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorConcatOfLiterals() throws Exception
    {
        String bsl = """
            While True Do
                Str = "a" + "b";
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorConcatOfOtherVariables() throws Exception
    {
        String bsl = """
            Str2 = "Some2";
            While True Do
                Str = Str2 + "a";
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorConcatWithoutAccumulation() throws Exception
    {
        String bsl = """
            Num = 0;
            Str2 = "Some2";
            While True Do
                Str = "a" + Num;
                Str = "b" + Str2;
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorAssignmentInLoop() throws Exception
    {
        String bsl = """
            Str = "";
            While True Do
                Str = "b";
                Str = Str + "hel";
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorResetAfterConcat() throws Exception
    {
        String bsl = """
            Str = "";
            While True Do
                Str = Str + "a";
                Str = "";
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testErrorConcatWithOtherVariableReset() throws Exception
    {
        String bsl = """
            Str = "";
            While True Do
                Str = Str + "a"; // error
                Other = "x";
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testErrorConcatInSubLoopWithResetInOuterLoop() throws Exception
    {
        String bsl = """
            Str = "";
            While True Do
                Str = "b";
                While True Do
                    Str = Str + "a"; // error
                EndDo;
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorResetInIf() throws Exception
    {
        String bsl = """
            Str = "";
            While True Do
                If True Then
                    Str = "";
                EndIf;
                Str = Str + "a";
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorResetCaseInsensitive() throws Exception
    {
        String bsl = """
            STR = "";
            While True Do
                STR = "b";
                str = str + "a";
            EndDo;
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }

    @Test
    public void testNoErrorConcatOutsideLoop() throws Exception
    {
        String bsl = """
            Str = "";
            Str = Str + "a";
            While True Do
                Str = "b";
            EndDo;
            Str = Str + "c";
            """;
        loadProcedureCode(bsl);
        assertMarkersEqualErrorComments();
    }
}
