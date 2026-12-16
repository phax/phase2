/*
 * Copyright (C) 2015-2026 Philip Helger (www.helger.com)
 * philip[at]helger[dot]com
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *         http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.helger.phase2.servlet.util;

import java.io.IOException;
import java.io.OutputStream;

import org.jspecify.annotations.NonNull;

import com.helger.annotation.Nonnegative;
import com.helger.annotation.WillNotClose;
import com.helger.base.enforce.ValueEnforcer;
import com.helger.base.io.iface.IWriteToStream;
import com.helger.base.io.stream.StreamHelper;
import com.helger.http.header.HttpHeaderMap;
import com.helger.phase2.util.http.IAS2HttpResponseHandler;

import jakarta.servlet.http.HttpServletResponse;

/**
 * An implementation of {@link IAS2HttpResponseHandler} that works upon a
 * {@link HttpServletResponse}.
 *
 * @author Philip Helger
 */
public class AS2OutputStreamCreatorHttpServletResponse implements IAS2HttpResponseHandler
{
  private final HttpServletResponse m_aHttpResponse;
  private final boolean m_bQuoteHeaderValues;

  /**
   * Constructor. HTTP header values are not quoted.
   *
   * @param aHttpResponse
   *        The HTTP servlet response to write to. May not be <code>null</code>.
   * @since 6.3.3
   */
  public AS2OutputStreamCreatorHttpServletResponse (@NonNull final HttpServletResponse aHttpResponse)
  {
    m_aHttpResponse = ValueEnforcer.notNull (aHttpResponse, "HttpResponse");
    m_bQuoteHeaderValues = false;
  }

  /**
   * Constructor
   *
   * @param aHttpResponse
   *        The HTTP servlet response to write to. May not be <code>null</code>.
   * @param bQuoteHeaderValues
   *        <code>true</code> if HTTP header values should be quoted, <code>false</code> if not.
   * @deprecated Quoting the whole HTTP header value creates invalid header values for most
   *             structured headers (see RFC 9110, section 5.6.4). It will be removed without
   *             replacement. Use {@link #AS2OutputStreamCreatorHttpServletResponse(HttpServletResponse)} instead.
   */
  @Deprecated (forRemoval = true, since = "6.3.3")
  public AS2OutputStreamCreatorHttpServletResponse (@NonNull final HttpServletResponse aHttpResponse, final boolean bQuoteHeaderValues)
  {
    m_aHttpResponse = ValueEnforcer.notNull (aHttpResponse, "HttpResponse");
    m_bQuoteHeaderValues = bQuoteHeaderValues;
  }

  /**
   * @return <code>true</code> if HTTP header values should be quoted, <code>false</code> if not.
   * @since 4.4.4
   * @deprecated Quoting the whole HTTP header value creates invalid header values for most
   *             structured headers (see RFC 9110, section 5.6.4). It will be removed without
   *             replacement.
   */
  @Deprecated (forRemoval = true, since = "6.3.3")
  public final boolean isQuoteHeaderHeaderValues ()
  {
    return m_bQuoteHeaderValues;
  }

  @SuppressWarnings ("removal")
  private void _addAllHeaders (@NonNull final HttpHeaderMap aHeaders)
  {
    if (m_bQuoteHeaderValues)
      aHeaders.forEachSingleHeader (m_aHttpResponse::addHeader, true, true);
    else
      aHeaders.forEachSingleHeader (m_aHttpResponse::addHeader, true);
  }

  public void sendHttpResponse (@Nonnegative final int nHttpResponseCode,
                                @NonNull final HttpHeaderMap aHeaders,
                                @NonNull @WillNotClose final IWriteToStream aData) throws IOException
  {
    // Set status code
    m_aHttpResponse.setStatus (nHttpResponseCode);

    // Add headers (unify always)
    _addAllHeaders (aHeaders);

    // Write response body
    final OutputStream aOS = StreamHelper.getBuffered (m_aHttpResponse.getOutputStream ());
    aData.writeTo (aOS);

    // Don't close the OutputStream - just flush it.
    aOS.flush ();
  }
}
