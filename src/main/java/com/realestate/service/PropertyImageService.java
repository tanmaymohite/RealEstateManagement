
package com.realestate.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.realestate.entity.Property;
import com.realestate.entity.PropertyImage;
import com.realestate.repository.PropertyImageRepository;
import com.realestate.repository.PropertyRepository;

@Service
public class PropertyImageService {

	private final PropertyImageRepository imageRepository;
	private final PropertyRepository propertyRepository;

	private final Path uploadDirectory = Paths.get("uploads", "properties").toAbsolutePath().normalize();

	public PropertyImageService(PropertyImageRepository imageRepository, PropertyRepository propertyRepository) {

		this.imageRepository = imageRepository;
		this.propertyRepository = propertyRepository;
	}

	// Upload an image for a property
	@Transactional
	public PropertyImage uploadImage(Long propertyId, MultipartFile file) {

		if (file == null || file.isEmpty()) {
			throw new IllegalArgumentException("Please select an image.");
		}

		String contentType = file.getContentType();

		if (contentType == null || !List.of("image/jpeg", "image/png", "image/webp").contains(contentType)) {

			throw new IllegalArgumentException("Only JPG, PNG and WEBP images are allowed.");
		}

		if (file.getSize() > 5 * 1024 * 1024) {
			throw new IllegalArgumentException("Image size must not exceed 5 MB.");
		}

		Property property = propertyRepository.findById(propertyId)
				.orElseThrow(() -> new IllegalArgumentException("Property not found."));

		try {
			Files.createDirectories(uploadDirectory);

			String originalFilename = file.getOriginalFilename();

			String extension = originalFilename != null && originalFilename.toLowerCase().endsWith(".png") ? ".png"
					: originalFilename != null && originalFilename.toLowerCase().endsWith(".webp") ? ".webp" : ".jpg";

			String filename = java.util.UUID.randomUUID() + extension;

			Path targetPath = uploadDirectory.resolve(filename).normalize();

			if (!targetPath.startsWith(uploadDirectory)) {
				throw new IllegalArgumentException("Invalid image filename.");
			}

			Files.copy(file.getInputStream(), targetPath);

			PropertyImage image = new PropertyImage();
			image.setImagePath("uploads/properties/" + filename);
			image.setProperty(property);

			boolean isFirstImage = imageRepository.findByPropertyId(propertyId).isEmpty();

			image.setPrimary(isFirstImage);

			return imageRepository.save(image);

		} catch (IOException e) {
			throw new IllegalStateException("Unable to upload property image.", e);
		}
	}

	// Get all images of a property
	public List<PropertyImage> getImagesByProperty(Long propertyId) {
		return imageRepository.findByPropertyId(propertyId);
	}

	// Get primary image of a property
	public String getPrimaryImagePath(Long propertyId) {

		return imageRepository.findByPropertyIdAndPrimaryTrue(propertyId).map(PropertyImage::getImagePath).orElse(null);
	}

	// Set an image as the primary image
	@Transactional
	public void setPrimaryImage(Long imageId) {

		PropertyImage selectedImage = imageRepository.findById(imageId)
				.orElseThrow(() -> new IllegalArgumentException("Image not found."));

		Long propertyId = selectedImage.getProperty().getId();

		List<PropertyImage> images = imageRepository.findByPropertyId(propertyId);

		for (PropertyImage image : images) {
			image.setPrimary(image.getId().equals(imageId));
		}

		imageRepository.saveAll(images);
	}

	// Delete an image
	@Transactional
	public void deleteImage(Long imageId) {

		PropertyImage image = imageRepository.findById(imageId)
				.orElseThrow(() -> new IllegalArgumentException("Image not found."));

		Long propertyId = image.getProperty().getId();

		try {
			Path imagePath = Paths.get(image.getImagePath()).toAbsolutePath().normalize();

			if (imagePath.startsWith(uploadDirectory)) {
				Files.deleteIfExists(imagePath);
			}

		} catch (IOException e) {
			throw new IllegalStateException("Unable to delete image file.", e);
		}

		imageRepository.delete(image);

		// If the deleted image was primary, select another image
		if (image.isPrimary()) {

			List<PropertyImage> remainingImages = imageRepository.findByPropertyId(propertyId);

			if (!remainingImages.isEmpty()) {
				PropertyImage newPrimary = remainingImages.get(0);
				newPrimary.setPrimary(true);
				imageRepository.save(newPrimary);
			}
		}
	}

	// Delete all images belonging to a property
	@Transactional
	public void deleteImagesByProperty(Long propertyId) {

		List<PropertyImage> images = imageRepository.findByPropertyId(propertyId);

		for (PropertyImage image : images) {

			try {
				Path imagePath = Paths.get(image.getImagePath()).toAbsolutePath().normalize();

				// Delete only files inside our property upload folder
				if (imagePath.startsWith(uploadDirectory)) {
					Files.deleteIfExists(imagePath);
				}

			} catch (IOException e) {
				throw new IllegalStateException("Unable to delete property image files.", e);
			}
		}

		// Delete image records from MySQL
		imageRepository.deleteAll(images);
	}

}
