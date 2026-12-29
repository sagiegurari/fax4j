package org.fax4j.spi.http;

import java.io.File;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.charset.Charset;
import java.net.URLEncoder;
import java.util.Iterator;
import java.util.Map.Entry;
import java.util.Properties;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.classic.methods.HttpPut;
import org.apache.hc.client5.http.classic.methods.HttpUriRequestBase;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.fax4j.FaxException;
import org.fax4j.common.Logger;
import org.fax4j.common.LoggerManager;
import org.fax4j.spi.http.HTTPRequest.ContentPart;
import org.fax4j.spi.http.HTTPRequest.ContentPartType;
import org.fax4j.spi.http.HTTPRequest.ContentType;

/**
 * This HTTP client is based on the Apache HTTP client and is used to submit HTTP requests.
 *
 * @author Sagie Gur-Ari
 * @version 1.12
 * @since 0.1
 */
public class ApacheHTTPClient extends AbstractHTTPClient {
    /**
     * This is the default constructor.
     */
    public ApacheHTTPClient() {
        super();
    }

    /**
     * This function creates and returns a new HTTP client.
     *
     * @return The new HTTP client
     */
    protected CloseableHttpClient createHttpClient() {
        // create HTTP client
        return HttpClients.createDefault();
    }

    /**
     * This function creates and returns a new HTTP method.
     *
     * @param url
     *            The target URL
     * @param httpMethod
     *            The HTTP method to use
     * @return The new HTTP method
     */
    protected HttpUriRequestBase createMethod(String url, HTTPMethod httpMethod) {
        if (httpMethod == null) {
            throw new FaxException("HTTP method not provided.");
        }
        if (url == null || url.length() == 0) {
            throw new FaxException("HTTP URL not provided.");
        }

        // create method
        HttpUriRequestBase httpMethodClient = null;
        switch (httpMethod) {
        case POST:
            httpMethodClient = new HttpPost(url);
            break;
        case GET:
            httpMethodClient = new HttpGet(url);
            break;
        case PUT:
            httpMethodClient = new HttpPut(url);
            break;
        }

        return httpMethodClient;
    }

    /**
     * This function creates and returns the HTTP response object.
     *
     * @param statusCode
     *            The HTTP response status code
     * @param responseContent
     *            The response content as string
     * @return The HTTP response object
     */
    protected HTTPResponse createHTTPResponse(int statusCode, String responseContent) {
        // create HTTP response
        HTTPResponse httpResponse = new HTTPResponse();
        httpResponse.setStatusCode(statusCode);
        httpResponse.setContent(responseContent);

        return httpResponse;
    }

    /**
     * This function appends the base URL (protocol, host, port and resource) to the provided buffer.
     *
     * @param buffer
     *            The buffer to update
     * @param resource
     *            The HTTP resource
     * @param configuration
     *            The HTTP configuration
     */
    protected void appendBaseURL(StringBuilder buffer, String resource, HTTPClientConfiguration configuration) {
        buffer.append("http");
        if (configuration.isSSL()) {
            buffer.append("s");
        }
        buffer.append("://");
        buffer.append(configuration.getHostName());
        int port = configuration.getPort();
        if (port > 0) {
            buffer.append(":");
            buffer.append(port);
        }
        if (resource != null && resource.length() > 0) {
            if (!resource.startsWith("/")) {
                buffer.append("/");
            }
            buffer.append(resource);
        }
    }

    /**
     * This function appends the parameters text to the base URL.
     *
     * @param buffer
     *            The buffer to update
     * @param parameters
     *            The parameters line
     */
    protected void appendParameters(StringBuilder buffer, String parameters) {
        if (parameters != null && parameters.length() > 0) {
            String updatedParameters = parameters;
            if (parameters.startsWith("?")) {
                updatedParameters = parameters.substring(1);
            }

            if (updatedParameters.length() > 0) {
                int currentLength = buffer.length();
                if (currentLength > 0 && buffer.charAt(currentLength - 1) == '/') {
                    int length = currentLength;
                    buffer.delete(length - 1, length);
                }

                // add separator
                buffer.append("?");

                try {
                    String[] parameterPairs = updatedParameters.split("&");
                    int amount = parameterPairs.length;
                    String parameterPair = null;
                    String[] values = null;
                    boolean addedParameters = false;
                    for (int index = 0; index < amount; index++) {
                        // get next element
                        parameterPair = parameterPairs[index];

                        // split to key/value
                        values = parameterPair.split("=");
                        if (values.length == 2) {
                            if (addedParameters) {
                                buffer.append("&");
                            }

                            buffer.append(URLEncoder.encode(values[0], StandardCharsets.UTF_8));
                            buffer.append("=");
                            buffer.append(URLEncoder.encode(values[1], StandardCharsets.UTF_8));

                            // set flag
                            addedParameters = true;
                        }
                    }
                } catch (Exception exception) {
                    throw new FaxException("Unable to encode parameters.", exception);
                }
            }
        }
    }

    /**
     * This function creates the full URL from the provided values.
     *
     * @param httpRequest
     *            The HTTP request to send
     * @param configuration
     *            HTTP client configuration
     * @return The full URL
     */
    protected String createURL(HTTPRequest httpRequest, HTTPClientConfiguration configuration) {
        // init buffer
        StringBuilder buffer = new StringBuilder(100);

        // create URL
        String resource = httpRequest.getResource();
        this.appendBaseURL(buffer, resource, configuration);
        String parameters = httpRequest.getParametersText();
        this.appendParameters(buffer, parameters);
        String url = buffer.toString();

        return url;
    }

    /**
     * This function sets the header properties in the HTTP method.
     *
     * @param httpRequest
     *            The HTTP request
     * @param httpMethodClient
     *            The apache HTTP method
     */
    protected void setupHTTPRequestHeaderProperties(HTTPRequest httpRequest, HttpUriRequestBase httpMethodClient) {
        // setup header properties
        Properties headerProperties = httpRequest.getHeaderProperties();
        if (headerProperties != null) {
            Iterator<Entry<Object, Object>> iterator = headerProperties.entrySet().iterator();
            Entry<Object, Object> entry = null;
            while (iterator.hasNext()) {
                // get next entry
                entry = iterator.next();

                // set header values
                httpMethodClient.setHeader((String) entry.getKey(), (String) entry.getValue());
            }
        }
    }

    /**
     * This function creates a string type request entity and populates it with the data from the provided HTTP request.
     *
     * @param httpRequest
     *            The HTTP request
     * @return The request entity
     */
    protected HttpEntity createStringRequestContent(HTTPRequest httpRequest) {
        HttpEntity requestEntity = null;
        String contentString = httpRequest.getContentAsString();
        if (contentString != null) {
            requestEntity = new StringEntity(contentString, org.apache.hc.core5.http.ContentType.create("text/plain"));
        }

        return requestEntity;
    }

    /**
     * This function creates a binary type request entity and populates it with the data from the provided HTTP request.
     *
     * @param httpRequest
     *            The HTTP request
     * @return The request entity
     */
    protected HttpEntity createBinaryRequestContent(HTTPRequest httpRequest) {
        HttpEntity requestEntity = null;
        byte[] contentBinary = httpRequest.getContentAsBinary();
        if (contentBinary != null) {
            requestEntity = new ByteArrayEntity(contentBinary,
                    org.apache.hc.core5.http.ContentType.APPLICATION_OCTET_STREAM);
        }

        return requestEntity;
    }

    /**
     * This function creates a multi part type request entity and populates it with the data from the provided HTTP
     * request.
     *
     * @param httpRequest
     *            The HTTP request
     * @param httpMethodClient
     *            The apache HTTP method
     * @return The request entity
     */
    protected HttpEntity createMultiPartRequestContent(HTTPRequest httpRequest, HttpUriRequestBase httpMethodClient) {
        HttpEntity requestEntity = null;
        ContentPart<?>[] contentParts = httpRequest.getContentAsParts();
        if (contentParts != null) {
            int partsAmount = contentParts.length;

            if (partsAmount > 0) {
                MultipartEntityBuilder multipartBuilder = MultipartEntityBuilder.create();

                ContentPart<?> contentPart = null;
                String name = null;
                Object content = null;
                ContentPartType contentPartType = null;
                for (int index = 0; index < partsAmount; index++) {
                    // get next part
                    contentPart = contentParts[index];

                    if (contentPart != null) {
                        // get part values
                        name = contentPart.getName();
                        content = contentPart.getContent();
                        contentPartType = contentPart.getType();

                        // create new part
                        switch (contentPartType) {
                        case FILE:
                            File file = (File) content;
                            if (!file.isFile()) {
                                throw new FaxException("Fax file: " + file.getAbsolutePath() + " not found.");
                            }
                            multipartBuilder.addBinaryBody(name, file);
                            break;
                        case STRING:
                            multipartBuilder.addTextBody(name, (String) content);
                            break;
                        default:
                            throw new FaxException("Unsupported content type provided: " + contentPartType);
                        }
                    }
                }
                requestEntity = multipartBuilder.build();
            }
        }

        return requestEntity;
    }

    /**
     * This function sets the request content.
     *
     * @param httpRequest
     *            The HTTP request
     * @param httpMethodClient
     *            The apache HTTP method
     */
    protected void setRequestContent(HTTPRequest httpRequest, HttpUriRequestBase httpMethodClient) {
        // set content
        if (httpMethodClient instanceof HttpPost || httpMethodClient instanceof HttpPut) {
            HttpEntity requestEntity = null;
            ContentType contentType = httpRequest.getContentType();
            switch (contentType) {
            case STRING:
                requestEntity = this.createStringRequestContent(httpRequest);
                break;
            case BINARY:
                requestEntity = this.createBinaryRequestContent(httpRequest);
                break;
            case MULTI_PART:
                requestEntity = this.createMultiPartRequestContent(httpRequest, httpMethodClient);
                break;
            default:
                throw new FaxException("Unsupported content type: " + contentType);
            }

            httpMethodClient.setEntity(requestEntity);
        }
    }

    /**
     * Submits the HTTP request and returns the HTTP response.
     *
     * @param httpRequest
     *            The HTTP request to send
     * @param httpClientConfiguration
     *            HTTP client configuration
     * @param httpMethod
     *            The HTTP method to use
     * @return The HTTP response
     */
    public HTTPResponse submitHTTPRequest(HTTPRequest httpRequest, HTTPClientConfiguration httpClientConfiguration,
            HTTPMethod httpMethod) {
        // create HTTP client
        // create URL
        String url = this.createURL(httpRequest, httpClientConfiguration);

        // create request
        HttpUriRequestBase httpMethodClient = this.createMethod(url, httpMethod);

        // setup header properties
        this.setupHTTPRequestHeaderProperties(httpRequest, httpMethodClient);

        // set content
        this.setRequestContent(httpRequest, httpMethodClient);

        // get logger
        LoggerManager loggerManager = LoggerManager.getInstance();
        Logger logger = loggerManager.getLogger();

        try {
            logger.logDebug(new Object[] { "Submitting HTTP request: ", httpMethodClient.getUri() }, null);
        } catch (URISyntaxException exception) {
            logger.logDebug(new Object[] { "Submitting HTTP request" }, null);
        }
        HTTPResponse httpResponse;
        try (CloseableHttpClient client = this.createHttpClient()) {
            httpResponse = client.execute(httpMethodClient, response -> {
                int statusCode = response.getCode();
                if (statusCode >= 400) {
                    throw new FaxException("Error while invoking HTTP request, return status code: " + statusCode);
                }

                HttpEntity entity = response.getEntity();
                String responseContent = entity == null ? null
                        : EntityUtils.toString(entity, this.getEntityCharset(entity), Integer.MAX_VALUE);
                return this.createHTTPResponse(statusCode, responseContent);
            });
        } catch (FaxException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new FaxException("Error while executing HTTP request.", exception);
        }

        return httpResponse;
    }

    private Charset getEntityCharset(HttpEntity entity) {
        org.apache.hc.core5.http.ContentType contentType = org.apache.hc.core5.http.ContentType
                .parseLenient(entity.getContentType());
        return contentType == null ? StandardCharsets.UTF_8 : contentType.getCharset(StandardCharsets.UTF_8);
    }
}
