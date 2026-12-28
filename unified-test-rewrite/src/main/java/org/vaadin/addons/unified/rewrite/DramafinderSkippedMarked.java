package org.vaadin.addons.unified.rewrite;

import java.util.ArrayList;
import java.util.List;
import org.openrewrite.ExecutionContext;
import org.openrewrite.Recipe;
import org.openrewrite.TreeVisitor;
import org.openrewrite.java.JavaIsoVisitor;
import org.openrewrite.java.tree.Comment;
import org.openrewrite.java.tree.Flag;
import org.openrewrite.java.tree.J;
import org.openrewrite.java.tree.JavaType;
import org.openrewrite.java.tree.Space;
import org.openrewrite.java.tree.TextComment;
import org.openrewrite.java.tree.TypeUtils;
import org.openrewrite.marker.Markers;

/**
 * A Dramafinder test class the migration skips, because it uses a base class member no rule converts or
 * extends the project's own base class, gets a Migration Marker above the class saying so, and so does that base
 * class: otherwise nothing in the output says it was skipped.
 */
public class DramafinderSkippedMarked extends Recipe {

    static final String PREFIX = "not migrated: ";

    @Override
    public String getDisplayName() {
        return "Mark Dramafinder tests the migration skips";
    }

    @Override
    public String getDescription() {
        return "Leaves a Migration Marker on Dramafinder test classes the migration skips, naming the base class "
                + "members, or the project's own base class, that kept them from migrating.";
    }

    @Override
    public TreeVisitor<?, ExecutionContext> getVisitor() {
        return new JavaIsoVisitor<>() {
            @Override
            public J.ClassDeclaration visitClassDeclaration(J.ClassDeclaration classDecl, ExecutionContext ctx) {
                J.ClassDeclaration c = super.visitClassDeclaration(classDecl, ctx);
                String text = skipped(classDecl, ctx);
                if (text == null || c.getComments().stream().anyMatch(comment -> comment instanceof TextComment t
                        && t.getText().contains("TODO unified: " + PREFIX))) {
                    return c;
                }
                List<Comment> comments = new ArrayList<>(c.getPrefix().getComments());
                comments.add(new TextComment(false, " TODO unified: " + PREFIX + text, "\n" + c.getPrefix().getIndent(),
                        Markers.EMPTY));
                return c.withPrefix(Space.build(c.getPrefix().getWhitespace(), comments));
            }
        };
    }

    /** What keeps the class from migrating and what to do about it; {@code null} when it migrates or isn't Dramafinder's. */
    private static String skipped(J.ClassDeclaration c, ExecutionContext ctx) {
        String projectBase = Dramafinder.projectBaseReason(c);
        if (projectBase != null) {
            if (projectBase.equals(Dramafinder.PROJECT_BASE)) {
                return projectBase + "; convert it by hand, together with the tests that extend it";
            }
            JavaType.FullyQualified parent = TypeUtils.asFullyQualified(c.getExtends().getType());
            // extending Dramafinder's base class instead silently drops the parent's lifecycle methods, or its tests
            return projectBase + (parent.hasFlags(Flag.Abstract)
                    ? "; move what " + parent.getClassName() + " does into this test or a helper class and extend "
                            + "Dramafinder's base class directly, then run the migration again"
                    : "; convert it by hand, and keep the tests it inherits from " + parent.getClassName());
        }
        List<String> blockers = Dramafinder.isDramafinderClass(c)
                ? Dramafinder.blockers(c, DramafinderCopies.of(ctx)) : List.of();
        return blockers.isEmpty() ? null
                : String.join(", ", blockers) + "; convert them by hand, then run the migration again";
    }
}
