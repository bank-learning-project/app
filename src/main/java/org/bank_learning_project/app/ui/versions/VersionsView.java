package org.bank_learning_project.app.ui.versions;

import com.vaadin.flow.component.dependency.StyleSheet;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.grid.GridVariant;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Main;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.VaadinServlet;
import org.bank_learning_project.app.versions.VersionReport;
import org.bank_learning_project.app.versions.VersionReport.Row;

/**
 * Displays the project's pinned and observed component versions at {@code /versions}.
 */
@Route("versions")
@PageTitle("Versions")
@StyleSheet("styles/versions.css")
public class VersionsView extends Main {

    /** Shows the source of each observation alongside the pinned version. */
    public VersionsView() {
        addClassName("versions-view");

        var grid = new Grid<Row>();
        grid.setAriaLabel("Component versions");
        grid.setSelectionMode(Grid.SelectionMode.NONE);
        grid.setAllRowsVisible(true);
        grid.addThemeVariants(GridVariant.ROW_STRIPES, GridVariant.WRAP_CELL_CONTENT);

        grid.addColumn(Row::component).setHeader("Component")
                .setRowHeader(true).setFrozen(true).setWidth("8rem").setFlexGrow(1)
                .setPartNameGenerator(row -> "component-name");
        grid.addColumn(Row::pinned).setHeader("Pinned version")
                .setWidth("9rem").setFlexGrow(1).setPartNameGenerator(row -> "pinned-version");
        grid.addColumn(Row::observed).setHeader("Observed version")
                .setWidth("12rem").setFlexGrow(4);
        grid.addColumn(Row::source).setHeader("Source")
                .setWidth("9rem").setFlexGrow(1).setPartNameGenerator(row -> "version-source");

        var servlet = VaadinServlet.getCurrent();
        var context = servlet == null ? null : servlet.getServletContext();
        grid.setItems(VersionReport.read(context));
        add(new H1("Versions"), grid);
    }
}
