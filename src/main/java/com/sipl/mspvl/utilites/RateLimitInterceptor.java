//package com.sipl.mspvl.utilites;
//
//import java.io.IOException;
//import java.time.Duration;
//import java.util.concurrent.ConcurrentHashMap;
//
//import javax.servlet.Filter;
//import javax.servlet.FilterChain;
//import javax.servlet.FilterConfig;
//import javax.servlet.ServletException;
//import javax.servlet.ServletRequest;
//import javax.servlet.ServletResponse;
//import javax.servlet.http.HttpServletRequest;
//import javax.servlet.http.HttpServletResponse;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.stereotype.Component;
//
//import com.sipl.mspvl.response.RestApiResponse;
//
//import io.github.bucket4j.Bandwidth;
//import io.github.bucket4j.Bucket;
//import io.github.bucket4j.Bucket4j;
//import io.github.bucket4j.ConsumptionProbe;
//import io.github.bucket4j.Refill;
//import lombok.extern.slf4j.Slf4j;
//
//@Slf4j
//@Component
//public class RateLimitInterceptor implements Filter {
//
//	@Value("${rate.limit.tokens}")
//	private int tokens;
//
//	@Value("${rate.limit.refill.amount}")
//	private int refillAmount;
//
//	@Value("${rate.limit.refill.period.minutes}")
//	private int refillPeriodMinutes;
//
//	@Value("${base.url}")
//	private String baseUrl;
//
//	private final ConcurrentHashMap<String, Bucket> bucketMap = new ConcurrentHashMap<>();
//
//	@Override
//	public void init(FilterConfig filterConfig) throws ServletException {
//	}
//
//	@Override
//	public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain filterChain)
//			throws IOException, ServletException {
//		log.info("<<start>> doFilter<<start>>");
//		HttpServletRequest request = (HttpServletRequest) servletRequest;
//		log.info("Request " + request.getRequestURI());
//		HttpServletResponse response = (HttpServletResponse) servletResponse;
//		log.info("ApiResponse+" + response);
//		String path = getEndpointPath(request.getRequestURI());
//		try {
//			Bucket bucket = getBucket(path);
//			log.info("<<start>>Enter into probe<<start>>");
//			ConsumptionProbe probe = bucket.tryConsumeAndReturnRemaining(1);
//			log.info("Probe+" + probe);
//			if (probe.isConsumed()) {
//				log.info("<<start>>probe.isConsumed()<<start>>");
//				filterChain.doFilter(servletRequest, servletResponse);
//			} else {
//				RestApiResponse apiResponse = new RestApiResponse(429,
//						"You have reached the maximum number of requests allowed. Please try again later");
//				respondWithApiResponse(response, apiResponse);
//			}
//
//		} catch (Exception e) {
//			log.error("An error occurred while processing the request", e);
//			// String errorMessage = "An error occurred while processing your request.
//			// Please try again later.";
//			RestApiResponse apiResponse = new RestApiResponse(500, e.getMessage());
//			throw e;
//			// respondWithApiResponse(response, apiResponse);
//		}
//	}
//
//	@Override
//	public void destroy() {
//	}
//
//	private void respondWithApiResponse(HttpServletResponse response, RestApiResponse apiResponse) throws IOException {
//		log.info("<<start>>Enter into respondWithApiResponse<<start>>");
//		response.setStatus(apiResponse.getStatus());
//		response.setContentType("application/json");
//
//		// Customizing the error response message
//		String errorMessage = "You have exceeded the rate limit for this endpoint. Please try again later.";
//		String jsonResponse = "{\"error\": \"" + errorMessage + "\", \"message\": \"" + apiResponse.getMessage()
//				+ "\"}";
//
//		response.getWriter().write(jsonResponse);
//		response.getWriter().flush(); // Ensure response is sent immediately
//		response.getWriter().close(); // Close the writer to release resources
//
//		throw new RateLimitExceeded(errorMessage);
//	}
//
//	private synchronized Bucket getBucket(String path) {
//		log.info("<<start>>Enter into getBucket<<start>>");
//		return bucketMap.computeIfAbsent(path, key -> createBucket());
//	}
//
//	public Bucket createBucket() {
//		Bandwidth limit = Bandwidth.classic(tokens,
//				Refill.intervally(refillAmount, Duration.ofMinutes(refillPeriodMinutes)));
//		return Bucket4j.builder().addLimit(limit).build();
//	}
//
//	private String getEndpointPath(String requestURI) {
//		// Assuming that the endpoint path is the part after the base URL
//		if (requestURI.startsWith(baseUrl)) {
//			return requestURI.substring(baseUrl.length());
//		}
//		return requestURI;
//	}
//}
//
