package com.bcp.atla.fwk.core.error.handler.interpolator;

import edu.umd.cs.findbugs.annotations.SuppressFBWarnings;
import io.quarkus.runtime.LocalesBuildTimeConfig;
import jakarta.validation.MessageInterpolator;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.eclipse.microprofile.config.Config;
import org.hibernate.validator.internal.engine.path.PathImpl;
import org.hibernate.validator.messageinterpolation.HibernateMessageInterpolatorContext;
import org.hibernate.validator.messageinterpolation.ResourceBundleMessageInterpolator;
import org.hibernate.validator.spi.messageinterpolation.LocaleResolver;
import org.hibernate.validator.spi.resourceloading.ResourceBundleLocator;
import org.jboss.logging.Logger;


@SuppressFBWarnings({"IMC_IMMATURE_CLASS_NO_TOSTRING", "NAB_NEEDLES_BOOLEAN_CONSTANT_CONVERSION"})
public class DefaultConstraintInterpolator extends ResourceBundleMessageInterpolator {
  
  private static final Logger LOG = Logger.getLogger(DefaultConstraintInterpolator.class);
  
  private final Config config;
  
  public DefaultConstraintInterpolator(
      ResourceBundleLocator resourceBundleLocator,
      LocaleResolver resolver,
      LocalesBuildTimeConfig locale,
      Config configProvider) {
    
    super(
        resourceBundleLocator,
        locale.locales(),
        locale.defaultLocale()
            .orElse(Locale.US),
        resolver,
        false);
    this.config = configProvider;
  }
  
  public String interpolate(String message, MessageInterpolator.Context context) {
    HibernateMessageInterpolatorContext hibernateContext = (HibernateMessageInterpolatorContext) context;
    PathImpl path = (PathImpl) hibernateContext.getPropertyPath();
    String obj = hibernateContext.getRootBeanType().getSimpleName().replace("_Subclass", "");
    String cons = hibernateContext.getConstraintDescriptor().getAnnotation().annotationType().getSimpleName();
    String newMessage = "{" + obj + "." + path + "." + cons + "}";
    String resp = super.interpolate(newMessage, context);
    if (resp.equals(newMessage))
      resp = super.interpolate(message, context);
    String splitValue = "<toSplit>";
    String pathNodes = getPathNodes(path, cons);
    LOG.debug("Message Bundle Key: " + pathNodes);
    String response = resp.concat(splitValue).concat(pathNodes);
    Boolean detailed = this.config.getOptionalValue("atla.quarkus.validation.detailed", Boolean.class).orElse(Boolean.FALSE);
    if (detailed)
      return path.getLeafNode() + " -> " + path.getLeafNode();
    return path.getLeafNode() + " " + path.getLeafNode();
  }
  
  private String getPathNodes(PathImpl path, String cons) {
    List<String> nodeList = new ArrayList<>();
    path.forEach(node -> nodeList.add(node.getName()));
    Objects.requireNonNull(nodeList);
    return (nodeList.size() > 1) ? ((String) IntStream.range(1, nodeList.size())
            .<CharSequence>mapToObj(nodeList::get)
            .collect(Collectors.joining(".")))
            .concat(cons) :
        path.getLeafNode().getName().concat(".").concat(cons);
  }
}
