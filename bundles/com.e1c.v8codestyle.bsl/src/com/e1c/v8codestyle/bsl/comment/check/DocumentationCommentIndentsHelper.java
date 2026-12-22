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
package com.e1c.v8codestyle.bsl.comment.check;

import java.util.ArrayList;
import java.util.List;

/**
 * The documentation comment indents helper.
 *
 * @author Artem Samohvalov
 */
public final class DocumentationCommentIndentsHelper
{
    public static final String COMMENT_PREFIX = "//"; //$NON-NLS-1$
    public static final int COMMENT_PREFIX_LENGTH = COMMENT_PREFIX.length();
    public static final int TABULATION_SPACE_COUNT = 4;
    public static final String TABULATION_SPACE = " ".repeat(TABULATION_SPACE_COUNT); //$NON-NLS-1$
    public static final char ANNOTATION_PREFIX = '@';

    /**
     * Checks if is mixed tabs and spaces.
     *
     * @param line the line, cannot be {@code null}
     * @return true, if is mixed tabs and spaces
     */
    public static boolean isMixedTabsAndSpaces(String line)
    {
        if (line.length() <= COMMENT_PREFIX_LENGTH)
        {
            return false;
        }

        char first = line.charAt(COMMENT_PREFIX_LENGTH);

        if (first != ' ' && first != '\t')
        {
            return false;
        }

        for (int i = COMMENT_PREFIX_LENGTH + 1; i < line.length(); ++i)
        {
            char current = line.charAt(i);

            if (current != ' ' && current != '\t')
            {
                break;
            }

            if (current != first)
            {
                return true;
            }
        }

        return false;
    }

    /**
     * Gets the indent length.
     *
     * @param line the line, cannot be {@code null}
     * @return the indent length
     */
    public static int getIndentLength(String line)
    {
        int i = COMMENT_PREFIX_LENGTH;

        while (i < line.length() && (line.charAt(i) == ' ' || line.charAt(i) == '\t'))
        {
            ++i;
        }

        return i - COMMENT_PREFIX_LENGTH;
    }

    /**
     * Find mixed lines.
     *
     * @param lines the lines, cannot be {@code null}
     * @param onlyFirst find only first mixed line
     * @return the list of line numbers, never be {@code null}
     */
    public static List<Integer> findMixedLines(List<String> lines, boolean onlyFirst)
    {
        List<Integer> result = new ArrayList<>();

        for (int i = 0; i < lines.size(); ++i)
        {
            if (isMixedTabsAndSpaces(lines.get(i)))
            {
                result.add(i);

                if (onlyFirst)
                    break;
            }
        }

        return result;
    }

    /**
     * Gets the indent width.
     *
     * @param line the line, cannot be @{code null}
     * @return the indent width
     */
    public static int getIndentWidth(String line)
    {
        if (line.length() < COMMENT_PREFIX_LENGTH)
            return 0;

        int indent = 0;

        for (int i = COMMENT_PREFIX_LENGTH; i < line.length(); ++i)
        {
            char c = line.charAt(i);

            if (c == ' ')
            {
                ++indent;
            }
            else if (c == '\t')
            {
                indent += TABULATION_SPACE_COUNT;
            }
            else
            {
                break;
            }
        }

        return indent;
    }

    /**
     * Checks if the comment line contains an annotation, for example \@skip-check
     *
     * @param line the line, cannot be {@code null}
     * @return true, if the line contains an annotation
     */
    public static boolean isAnnotationLine(String line)
    {
        int i = COMMENT_PREFIX_LENGTH;

        while (i < line.length() && (line.charAt(i) == ' ' || line.charAt(i) == '\t'))
        {
            ++i;
        }

        return i < line.length() && line.charAt(i) == ANNOTATION_PREFIX;
    }

    private DocumentationCommentIndentsHelper()
    {
    }
}
