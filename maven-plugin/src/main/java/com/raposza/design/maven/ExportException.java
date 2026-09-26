// Copyright (c) 2026 bentzn
// SPDX-License-Identifier: Apache-2.0
package com.raposza.design.maven;

/**
 * An export that did not produce its PNG. The message names the source file.
 *
 * Author Claude/bentzn
 * Generated 2026-09-25T09:00:00Z
 */
public class ExportException extends Exception {

    private static final long serialVersionUID = 1L;


    /**
     * @param strMessage what failed, naming the file
     */
    public ExportException(String strMessage) {
        super(strMessage);
    }


    /**
     * @param strMessage what failed, naming the file
     * @param cause the underlying failure
     */
    public ExportException(String strMessage, Throwable cause) {
        super(strMessage, cause);
    }

}
