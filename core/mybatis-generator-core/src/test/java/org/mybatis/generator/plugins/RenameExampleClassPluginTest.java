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

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Properties;

import org.junit.jupiter.api.Test;
import org.mybatis.generator.api.FullyQualifiedTable;
import org.mybatis.generator.api.IntrospectedTable;
import org.mybatis.generator.api.KnownRuntime;
import org.mybatis.generator.config.Context;
import org.mybatis.generator.config.ModelGeneratorConfiguration;
import org.mybatis.generator.config.TableConfiguration;

class RenameExampleClassPluginTest {
    @Test
    void renamesOnlyTheClassByDefault() {
        var table = rename(new Properties());
        assertThat(table.getExampleType()).isEqualTo("model.ItemCriteria");
        assertThat(table.getSelectByExampleStatementId()).isEqualTo("selectByExample");
    }

    @Test
    void renamesExampleMethodsWhenEnabled() {
        var properties = new Properties();
        properties.setProperty("renameMethods", "true");
        var table = rename(properties);
        assertThat(table.getExampleType()).isEqualTo("model.ItemCriteria");
        assertThat(table.getCountByExampleStatementId()).isEqualTo("countByCriteria");
        assertThat(table.getDeleteByExampleStatementId()).isEqualTo("deleteByCriteria");
        assertThat(table.getSelectByExampleStatementId()).isEqualTo("selectByCriteria");
        assertThat(table.getSelectByExampleWithBLOBsStatementId()).isEqualTo("selectByCriteriaWithBLOBs");
        assertThat(table.getUpdateByExampleStatementId()).isEqualTo("updateByCriteria");
        assertThat(table.getUpdateByExampleSelectiveStatementId()).isEqualTo("updateByCriteriaSelective");
        assertThat(table.getUpdateByExampleWithBLOBsStatementId()).isEqualTo("updateByCriteriaWithBLOBs");
        assertThat(table.getSelectByPrimaryKeyStatementId()).isEqualTo("selectByPrimaryKey");
    }

    private IntrospectedTable rename(Properties properties) {
        var model = new ModelGeneratorConfiguration.Builder()
                .withTargetPackage("model")
                .withTargetProject("test")
                .build();
        var context = new Context.Builder().withId("test").withModelGeneratorConfiguration(model).build();
        var table = new IntrospectedTable.Builder()
                .withContext(context)
                .withKnownRuntime(KnownRuntime.MYBATIS3)
                .withFullyQualifiedTable(new FullyQualifiedTable.Builder()
                        .withContext(context).withIntrospectedTableName("ITEM").build())
                .withTableConfiguration(new TableConfiguration.Builder().withTableName("ITEM").build())
                .build();
        var plugin = new RenameExampleClassPlugin();
        properties.setProperty("searchString", "Example");
        properties.setProperty("replaceString", "Criteria");
        plugin.setProperties(properties);
        assertThat(plugin.validate(new ArrayList<>())).isTrue();
        plugin.initialized(table);
        return table;
    }
}
