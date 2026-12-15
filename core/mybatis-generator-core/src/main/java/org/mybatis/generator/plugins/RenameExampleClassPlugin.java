/*
 *    Copyright 2006-2026 the original author or authors.
 *
 *    Licensed under the Apache License, Version 2.0 (the "License");
 *    you may not use this file except in compliance with the License.
 *    You may obtain a copy of the License at
 *
 *       https://www.apache.org/licenses/LICENSE-2.0
 *
 *    Unless required by applicable law or agreed to in writing, software
 *    distributed under the License is distributed on an "AS IS" BASIS,
 *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *    See the License for the specific language governing permissions and
 *    limitations under the License.
 */
package org.mybatis.generator.plugins;

import static org.mybatis.generator.internal.util.StringUtility.stringHasValue;
import static org.mybatis.generator.internal.util.messages.Messages.getString;

import java.util.List;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;

import org.jspecify.annotations.Nullable;
import org.mybatis.generator.api.IntrospectedTable;
import org.mybatis.generator.api.PluginAdapter;

/**
 * This plugin demonstrates overriding the initialized() method to rename the
 * generated example classes. Instead of xxxExample, the classes will be named
 * xxxCriteria.
 *
 * <p>This plugin accepts the following properties:
 *
 * <ul>
 * <li><code>searchString</code> (required) the regular expression of the name
 * search.</li>
 * <li><code>replaceString</code> (required) the replacement String.</li>
 * <li><code>renameMethods</code> (optional) apply the same regular expression to
 * example-based mapper method names. Defaults to false.</li>
 * </ul>
 *
 * <p>For example, to change the name of the generated Example classes from
 * xxxExample to xxxCriteria, specify the following:
 *
 * <dl>
 * <dt>searchString</dt>
 * <dd>Example$</dd>
 * <dt>replaceString</dt>
 * <dd>Criteria</dd>
 * </dl>
 *
 * @author Jeff Butler
 */
public class RenameExampleClassPlugin extends PluginAdapter {
    private @Nullable String replaceString;
    private @Nullable Pattern pattern;
    private boolean renameMethods;

    @Override
    public boolean validate(List<String> warnings) {
        String searchString = properties.getProperty("searchString"); //$NON-NLS-1$
        replaceString = properties.getProperty("replaceString"); //$NON-NLS-1$

        boolean valid = stringHasValue(searchString) && stringHasValue(replaceString);

        if (valid) {
            pattern = Pattern.compile(searchString);
            renameMethods = Boolean.parseBoolean(properties.getProperty("renameMethods")); //$NON-NLS-1$
        } else {
            if (!stringHasValue(searchString)) {
                warnings.add(getString("ValidationError.18", //$NON-NLS-1$
                        "RenameExampleClassPlugin", //$NON-NLS-1$
                        "searchString")); //$NON-NLS-1$
            }
            if (!stringHasValue(replaceString)) {
                warnings.add(getString("ValidationError.18", //$NON-NLS-1$
                        "RenameExampleClassPlugin", //$NON-NLS-1$
                        "replaceString")); //$NON-NLS-1$
            }
        }

        return valid;
    }

    @Override
    public void initialized(IntrospectedTable table) {
        var search = pattern;
        var replacement = replaceString;
        if (search == null || replacement == null) {
            return;
        }

        UnaryOperator<String> rename = name -> search.matcher(name).replaceAll(replacement);
        table.setExampleType(rename.apply(table.getExampleType()));
        if (renameMethods) {
            table.setCountByExampleStatementId(rename.apply(table.getCountByExampleStatementId()));
            table.setDeleteByExampleStatementId(rename.apply(table.getDeleteByExampleStatementId()));
            table.setSelectByExampleStatementId(rename.apply(table.getSelectByExampleStatementId()));
            table.setSelectByExampleWithBLOBsStatementId(rename.apply(table.getSelectByExampleWithBLOBsStatementId()));
            table.setUpdateByExampleStatementId(rename.apply(table.getUpdateByExampleStatementId()));
            table.setUpdateByExampleSelectiveStatementId(rename.apply(table.getUpdateByExampleSelectiveStatementId()));
            table.setUpdateByExampleWithBLOBsStatementId(rename.apply(table.getUpdateByExampleWithBLOBsStatementId()));
        }
    }
}
