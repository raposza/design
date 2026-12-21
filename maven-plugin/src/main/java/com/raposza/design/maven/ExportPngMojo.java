// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.maven;

import java.awt.FontFormatException;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * Renders one SVG to one PNG during the consumer's build, bound to
 * {@code generate-resources}. One execution per image.
 * <p>
 * The field names are the POM element names a consumer writes, so they are
 * plain words rather than prefixed.
 *
 * <pre>
 * &lt;plugin&gt;
 *     &lt;groupId&gt;com.raposza.design&lt;/groupId&gt;
 *     &lt;artifactId&gt;raposza-design-maven-plugin&lt;/artifactId&gt;
 *     &lt;version&gt;...&lt;/version&gt;
 *     &lt;executions&gt;
 *         &lt;execution&gt;
 *             &lt;id&gt;icon&lt;/id&gt;
 *             &lt;goals&gt;&lt;goal&gt;export-png&lt;/goal&gt;&lt;/goals&gt;
 *             &lt;configuration&gt;
 *                 &lt;source&gt;${project.basedir}/src/main/svg/icon.svg&lt;/source&gt;
 *                 &lt;target&gt;${project.build.outputDirectory}/icon.png&lt;/target&gt;
 *                 &lt;size&gt;512&lt;/size&gt;
 *             &lt;/configuration&gt;
 *         &lt;/execution&gt;
 *     &lt;/executions&gt;
 * &lt;/plugin&gt;
 * </pre>
 *
 * Author Claude/bentzn
 * Generated 2026-09-25T09:00:00Z
 * Updated 2026-12-09T10:44:32Z - the font registration shared with {@link ExportIcoMojo}
 */
@Mojo(name = "export-png", defaultPhase = LifecyclePhase.GENERATE_RESOURCES)
public class ExportPngMojo extends AbstractMojo {

    /** the SVG to render */
    @Parameter(required = true)
    private File source;

    /** the PNG to write; its directory is created when missing */
    @Parameter(required = true)
    private File target;

    /** width and height of the PNG in px */
    @Parameter(required = true)
    private int size;

    /** font files registered before rendering, for text that names them */
    @Parameter
    private List<File> fonts;


    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        registerFonts(fonts);
        try {
            SvgPng.Result res = SvgPng.export(source.toPath(), target.toPath(), size);
            for (String strWarning : res.lstWarning()) {
                getLog().warn(source.getName() + ": " + strWarning);
            }
            getLog().info("exported " + source.getName() + " -> " + target + " at " + size + " x " + size + " px"
                    + (res.cntStripped() > 0 ? ", " + res.cntStripped() + " vendor declarations stripped" : ""));
        }
        catch (ExportException e) {
            throw new MojoFailureException(e.getMessage(), e);
        }
    }


    /**
     * registers the fonts of a {@code <fonts>} parameter
     *
     * @param fonts the files, or null when the parameter is left out
     * @throws MojoExecutionException when a file cannot be loaded as a font
     */
    static void registerFonts(List<File> fonts) throws MojoExecutionException {
        if (fonts == null || fonts.isEmpty())
            return;
        List<Path> lstFont = new ArrayList<>();
        for (File fileFont : fonts) {
            lstFont.add(fileFont.toPath());
        }
        try {
            SvgPng.registerFonts(lstFont);
        }
        catch (IOException | FontFormatException e) {
            throw new MojoExecutionException("a font in <fonts> could not be loaded: " + e.getMessage(), e);
        }
    }

}
