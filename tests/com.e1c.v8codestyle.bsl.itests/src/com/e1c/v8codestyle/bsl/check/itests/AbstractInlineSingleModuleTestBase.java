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
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.core.runtime.CoreException;

import com._1c.g5.v8.dt.validation.marker.StandardExtraInfo;
import com.e1c.g5.v8.dt.check.ICheck;

/**
 * The base of the tests that load the module code inline instead of a bundle resource.
 *
 * @author Artem Samohvalov
 */
public abstract class AbstractInlineSingleModuleTestBase
    extends AbstractSingleModuleTestBase
{
    private List<Integer> errors = new ArrayList<>();

    /**
     * Instantiates a new abstract inline single module test base.
     *
     * @param checkClass the check class, cannot be {@code null}
     */
    protected AbstractInlineSingleModuleTestBase(Class<? extends ICheck<?>> checkClass)
    {
        super(checkClass);
    }

    /**
     * Loads the module code and waits until validation finished.
     *
     * @param bsl the code of the module, cannot be {@code null}
     * @throws CoreException the core exception
     * @throws IOException Signals that an I/O exception has occurred.
     */
    protected void loadModuleCode(String bsl) throws CoreException, IOException
    {
        writeModuleContent(bsl.getBytes(StandardCharsets.UTF_8));
        fillErrorsInCode(bsl);
    }

    /**
     * Loads the procedure code and waits until validation finished.
     *
     * @param bsl the code of the module, cannot be {@code null}
     * @throws CoreException the core exception
     * @throws IOException Signals that an I/O exception has occurred.
     */
    protected void loadProcedureCode(String bsl) throws CoreException, IOException
    {
        StringBuilder builder = new StringBuilder();
        builder.append("Procedure A()\n");
        builder.append(bsl);
        if (!bsl.endsWith("\n"))
            builder.append('\n');
        builder.append("EndProcedure\n");

        writeModuleContent(builder.toString().getBytes(StandardCharsets.UTF_8));
        fillErrorsInCode(builder.toString());
    }

    /**
     * Assert markers equal.
     *
     * @param errorLines the error lines, cannot be {@code null}
     */
    protected void assertMarkersEqual(List<Integer> errorLines)
    {
        assertEquals(errorLines.stream().sorted().toList(), getMarkerLines().stream().sorted().toList());
    }

    /**
     * Assert markers empty.
     */
    protected void assertMarkersEmpty()
    {
        List<Integer> markers = getMarkerLines();
        assertTrue("Expected no markers, but found: " + markers, markers.isEmpty());
    }

    /**
     * Assert marker equal.
     *
     * @param errorLine the error line
     */
    protected void assertMarkerEqual(int errorLine)
    {
        List<Integer> errorLines = getMarkerLines();
        assertEquals("Expected one marker, but found: " + errorLines, errorLines.size(), 1);
        assertEquals(Integer.valueOf(errorLine), errorLines.get(0));
    }

    /**
     * Asserts that markers are placed on the lines marked with the {@code // error} comment in the code
     * loaded by {@link #loadModuleCode(String)} or {@link #loadProcedureCode(String)}. Line order is ignored,
     * but the number of markers must match. Call only after one of these load methods.
     *
     * Usage:
     * <pre>
     * String bsl = """
     *     Str = "Some";
     *     While True Do
     *         Str = Str + "Some"; // error
     *     EndDo;
     *     """;
     * loadProcedureCode(bsl);
     * assertMarkersEqualErrorComments();
     * </pre>
     */
    protected void assertMarkersEqualErrorComments()
    {
        assertEquals(errors.stream().sorted().toList(), getMarkerLines().stream().sorted().toList());
    }

    /**
     * Gets the marker lines.
     *
     * @return the marker lines, never be {@code null}
     */
    protected List<Integer> getMarkerLines()
    {
        return getModuleMarkers().stream()
            .map(m -> m.getExtraInfo().get(StandardExtraInfo.TEXT_LINE))
            .filter(Integer.class::isInstance)
            .map(Integer.class::cast)
            .toList();
    }

    private void fillErrorsInCode(String bsl)
    {
        errors.clear();

        String[] split = bsl.split("\n");
        for (int i = 0; i < split.length; ++i)
        {
            String line = split[i];
            if (line.stripTrailing().endsWith("// error"))
            {
                errors.add(i + 1);
            }
        }
    }
}
