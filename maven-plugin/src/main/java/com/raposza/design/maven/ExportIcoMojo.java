// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.maven;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.apache.maven.plugin.AbstractMojo;
import org.apache.maven.plugin.MojoExecutionException;
import org.apache.maven.plugin.MojoFailureException;
import org.apache.maven.plugins.annotations.LifecyclePhase;
import org.apache.maven.plugins.annotations.Mojo;
import org.apache.maven.plugins.annotations.Parameter;

/**
 * Renders one SVG to one ICO during the consumer's build, bound to
 * {@code generate-resources} - a favicon. One execution per ICO; each size is
 * a PNG image inside it, {@link SvgIco}.
 *
 * <pre>
 * &lt;execution&gt;
 *     &lt;id&gt;favicon&lt;/id&gt;
 *     &lt;goals&gt;&lt;goal&gt;export-ico&lt;/goal&gt;&lt;/goals&gt;
 *     &lt;configuration&gt;
 *         &lt;source&gt;${project.basedir}/src/main/svg/favicon.svg&lt;/source&gt;
 *         &lt;target&gt;${project.build.outputDirectory}/favicon.ico&lt;/target&gt;
 *         &lt;sizes&gt;&lt;size&gt;16&lt;/size&gt;&lt;size&gt;32&lt;/size&gt;&lt;size&gt;48&lt;/size&gt;&lt;/sizes&gt;
 *     &lt;/configuration&gt;
 * &lt;/execution&gt;
 * </pre>
 *
 * Author Claude/bentzn
 * Generated 2026-12-09T10:44:32Z
 */
@Mojo(name = "export-ico", defaultPhase = LifecyclePhase.GENERATE_RESOURCES)
public class ExportIcoMojo extends AbstractMojo {

    /** the SVG to render */
    @Parameter(required = true)
    private File source;

    /** the ICO to write; its directory is created when missing */
    @Parameter(required = true)
    private File target;

    /**
     * the sides in px, each 1 to 256; 16, 32 and 48 when left out. Integer[],
     * not int[]: Maven's configurator cannot set a primitive array
     */
    @Parameter
    private Integer[] sizes;

    /** font files registered before rendering, for text that names them */
    @Parameter
    private List<File> fonts;


    @Override
    public void execute() throws MojoExecutionException, MojoFailureException {
        ExportPngMojo.registerFonts(fonts);
        List<Integer> lstSize = SvgIco.LST_SIZE_DEFAULT;
        if (sizes != null && sizes.length > 0) {
            lstSize = new ArrayList<>();
            for (Integer nSize : sizes) {
                lstSize.add(nSize);
            }
        }
        try {
            SvgPng.Result res = SvgIco.export(source.toPath(), target.toPath(), lstSize);
            for (String strWarning : res.lstWarning()) {
                getLog().warn(source.getName() + ": " + strWarning);
            }
            getLog().info("exported " + source.getName() + " -> " + target + " at " + lstSize + " px"
                    + (res.cntStripped() > 0 ? ", " + res.cntStripped() + " vendor declarations stripped" : ""));
        }
        catch (ExportException e) {
            throw new MojoFailureException(e.getMessage(), e);
        }
    }

}
