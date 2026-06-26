package com.ruoyi.mining.deploy;

import com.ruoyi.common.exception.ServiceException;

public class ModelImageRefParser
{
    private static final String DEFAULT_REGISTRY = "docker.io";
    private static final String DEFAULT_PROJECT = "library";

    public ImageRef parse(String value)
    {
        String ref = value == null ? "" : value.trim();
        if (ref.isEmpty())
        {
            throw new ServiceException("Docker image address is required");
        }
        if (ref.contains("://") || ref.contains(" ") || ref.contains("\\"))
        {
            throw new ServiceException("Docker image address format is invalid");
        }

        String digest = null;
        int digestIndex = ref.indexOf('@');
        if (digestIndex >= 0)
        {
            digest = ref.substring(digestIndex + 1);
            ref = ref.substring(0, digestIndex);
            if (!digest.startsWith("sha256:") || digest.length() <= "sha256:".length())
            {
                throw new ServiceException("Docker image digest must use sha256 format");
            }
        }

        int slash = ref.lastIndexOf('/');
        int colon = ref.lastIndexOf(':');
        if (colon <= slash)
        {
            throw new ServiceException("Docker image address must include a tag, for example registry/project/name:1.0.0");
        }

        String tag = ref.substring(colon + 1);
        String namePart = ref.substring(0, colon);
        validatePart(tag, "Docker image tag");
        if (namePart.isEmpty())
        {
            throw new ServiceException("Docker image name is required");
        }

        String[] parts = namePart.split("/");
        String registry = DEFAULT_REGISTRY;
        String project;
        String imageName;

        if (parts.length == 1)
        {
            project = DEFAULT_PROJECT;
            imageName = parts[0];
        }
        else
        {
            int start = 0;
            if (isRegistry(parts[0]))
            {
                registry = parts[0];
                start = 1;
            }
            if (parts.length - start < 2)
            {
                project = DEFAULT_PROJECT;
                imageName = parts[start];
            }
            else
            {
                project = parts[start];
                imageName = join(parts, start + 1);
            }
        }

        validatePart(registry, "Docker registry");
        validatePart(project, "Docker project");
        validateImageName(imageName);

        ImageRef imageRef = new ImageRef();
        imageRef.setRegistry(registry);
        imageRef.setProject(project);
        imageRef.setImageName(imageName);
        imageRef.setTag(tag);
        imageRef.setDigest(digest);
        return imageRef;
    }

    private boolean isRegistry(String value)
    {
        return value.contains(".") || value.contains(":") || "localhost".equals(value);
    }

    private String join(String[] parts, int start)
    {
        StringBuilder builder = new StringBuilder();
        for (int i = start; i < parts.length; i++)
        {
            if (i > start) builder.append('/');
            builder.append(parts[i]);
        }
        return builder.toString();
    }

    private void validatePart(String value, String label)
    {
        if (value == null || value.isEmpty()
                || !value.matches("[A-Za-z0-9][A-Za-z0-9._:-]*"))
        {
            throw new ServiceException(label + " format is invalid");
        }
    }

    private void validateImageName(String value)
    {
        if (value == null || value.isEmpty()
                || !value.matches("[A-Za-z0-9][A-Za-z0-9._/-]*"))
        {
            throw new ServiceException("Docker image name format is invalid");
        }
    }

    public static class ImageRef
    {
        private String registry;
        private String project;
        private String imageName;
        private String tag;
        private String digest;

        public String getRegistry() { return registry; }
        public void setRegistry(String registry) { this.registry = registry; }
        public String getProject() { return project; }
        public void setProject(String project) { this.project = project; }
        public String getImageName() { return imageName; }
        public void setImageName(String imageName) { this.imageName = imageName; }
        public String getTag() { return tag; }
        public void setTag(String tag) { this.tag = tag; }
        public String getDigest() { return digest; }
        public void setDigest(String digest) { this.digest = digest; }
    }
}
