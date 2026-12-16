/*
 * The FreeBSD Copyright
 * Copyright 1994-2008 The FreeBSD Project. All rights reserved.
 * Copyright (C) 2013-2026 Philip Helger philip[at]helger[dot]com
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are
 * met:
 *
 *    1. Redistributions of source code must retain the above copyright
 *    notice, this list of conditions and the following disclaimer.
 *
 *    2. Redistributions in binary form must reproduce the above copyright
 *    notice, this list of conditions and the following disclaimer in the
 *    documentation and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE FREEBSD PROJECT ``AS IS'' AND ANY
 * EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE
 * IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR
 * PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE FREEBSD PROJECT OR
 * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
 * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
 * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
 * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
 * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
 * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 *
 * The views and conclusions contained in the software and documentation
 * are those of the authors and should not be interpreted as representing
 * official policies, either expressed or implied, of the FreeBSD Project.
 */
package com.helger.phase2.util.http;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import com.helger.annotation.concurrent.Immutable;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.http.header.HttpHeaderMap;
import com.helger.phase2.util.dump.IHTTPOutgoingDumper;

/**
 * Set HTTP header including logging
 *
 * @author Philip Helger
 */
@Immutable
public final class AS2HttpHeaderSetter
{
  private final AS2HttpClient m_aConn;
  private final IHTTPOutgoingDumper m_aOutgoingDumper;
  private final boolean m_bQuoteHeaderValues;

  /**
   * Constructor with debug support. HTTP header values are not quoted.
   *
   * @param aConn
   *        The HTTP URL connection to use. May not be <code>null</code>.
   * @param aOutgoingDumper
   *        An optional outgoing dumper, that will also receive all the headers. May be
   *        <code>null</code>.
   * @since 6.3.3
   */
  public AS2HttpHeaderSetter (@NonNull final AS2HttpClient aConn, @Nullable final IHTTPOutgoingDumper aOutgoingDumper)
  {
    m_aConn = ValueEnforcer.notNull (aConn, "Connection");
    m_aOutgoingDumper = aOutgoingDumper;
    m_bQuoteHeaderValues = false;
  }

  /**
   * Constructor with debug support
   *
   * @param aConn
   *        The HTTP URL connection to use. May not be <code>null</code>.
   * @param aOutgoingDumper
   *        An optional outgoing dumper, that will also receive all the headers. May be
   *        <code>null</code>.
   * @param bQuoteHeaderValues
   *        <code>true</code> if HTTP header values should be automatically quoted,
   *        <code>false</code> if not. This might be an interoperability issue. The receiving side
   *        must be able to unquote according to RFC 2616.
   * @deprecated Quoting the whole HTTP header value creates invalid header values for most
   *             structured headers (see RFC 9110, section 5.6.4). It will be removed without
   *             replacement. Use {@link #AS2HttpHeaderSetter(AS2HttpClient, IHTTPOutgoingDumper)}
   *             instead.
   */
  @Deprecated (forRemoval = true, since = "6.3.3")
  public AS2HttpHeaderSetter (@NonNull final AS2HttpClient aConn,
                              @Nullable final IHTTPOutgoingDumper aOutgoingDumper,
                              final boolean bQuoteHeaderValues)
  {
    m_aConn = ValueEnforcer.notNull (aConn, "Connection");
    m_aOutgoingDumper = aOutgoingDumper;
    m_bQuoteHeaderValues = bQuoteHeaderValues;
  }

  @SuppressWarnings ("removal")
  public void setHttpHeader (@NonNull final String sName, @NonNull final String sValue)
  {
    // Ensure the value is unified (and optionally quoted).
    // The underlying HttpClient does not do this automatically
    final String sUnifiedValue = m_bQuoteHeaderValues ? HttpHeaderMap.getUnifiedValue (sValue, true)
                                                      : HttpHeaderMap.getUnifiedValue (sValue);
    m_aConn.setHttpHeader (sName, sUnifiedValue);

    if (m_aOutgoingDumper != null)
      m_aOutgoingDumper.dumpHeader (sName, sUnifiedValue);
  }
}
