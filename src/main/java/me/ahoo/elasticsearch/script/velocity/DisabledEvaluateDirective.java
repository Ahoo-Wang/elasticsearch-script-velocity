/*
 *  Copyright [2021-present] [ahoo wang <ahoowang@qq.com> (https://github.com/Ahoo-Wang)].
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *       http://www.apache.org/licenses/LICENSE-2.0
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */

package me.ahoo.elasticsearch.script.velocity;

import org.apache.velocity.context.InternalContextAdapter;
import org.apache.velocity.exception.TemplateInitException;
import org.apache.velocity.runtime.RuntimeServices;
import org.apache.velocity.runtime.directive.Directive;
import org.apache.velocity.runtime.parser.node.Node;

import java.io.Writer;

/**
 * Replaces Velocity's built-in {@code #evaluate} and rejects every template that uses it, when it is compiled.
 * <p>
 * {@code #evaluate} parses a value as template source, which breaks two guarantees of this engine. A parameter that
 * reaches it runs as code, and the literal text in it is written as template text, not as a {@code $reference}, so it
 * is not encoded. And a {@code #macro} it defines is stored in the compiled template, which Elasticsearch shares between
 * requests, so one request could change what later requests render.
 * <p>
 * Velocity instantiates it through the public no-arg constructor.
 */
public class DisabledEvaluateDirective extends Directive {

    @Override
    public String getName() {
        return "evaluate";
    }

    @Override
    public int getType() {
        return LINE;
    }

    @Override
    public void init(RuntimeServices rs, InternalContextAdapter context, Node node) {
        throw new TemplateInitException("#evaluate is not supported by the velocity script engine [line " + getLine() + ", column " + getColumn()
                + "]; write the logic in the template itself, or reuse it with #macro", getTemplateName(), getColumn(), getLine());
    }

    @Override
    public boolean render(InternalContextAdapter context, Writer writer, Node node) {
        throw new UnsupportedOperationException("#evaluate is not supported");
    }
}
