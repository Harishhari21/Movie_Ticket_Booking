package com.ciniticket.controller.admin;

import com.ciniticket.dto.MovieDto;
import com.ciniticket.entity.Genre;
import com.ciniticket.entity.Movie;
import com.ciniticket.enums.CertificateType;
import com.ciniticket.enums.MovieStatus;
import com.ciniticket.service.MasterDataService;
import com.ciniticket.service.MovieService;
import com.ciniticket.util.PaginationUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin/movies")
public class AdminMovieController {

    @Autowired
    private MovieService movieService;

    @Autowired
    private MasterDataService masterDataService;

    @Value("${app.upload-dir:uploads}")
    private String uploadDir;

    @GetMapping
    public String listMovies(@RequestParam(value = "page", defaultValue = "0") int page, Model model) {
        model.addAttribute("movies", PaginationUtil.paginate(movieService.getAllMovies(), page, 20));
        return "admin/movies";
    }

    @GetMapping("/add")
    public String showAddMovieForm(Model model) {
        MovieDto movieDto = MovieDto.builder()
                .status(MovieStatus.NOW_SHOWING)
                .certificate("UA")
                .build();

        populateFormDependencies(model);
        model.addAttribute("movieDto", movieDto);
        return "admin/add-movie";
    }

    @PostMapping("/add")
    public String processAddMovie(@Valid @ModelAttribute("movieDto") MovieDto movieDto,
                                  BindingResult bindingResult,
                                  @RequestParam(value = "posterImageFile", required = false) MultipartFile posterImageFile,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        if (posterImageFile != null && !posterImageFile.isEmpty()) {
            try {
                String uploadedPath = handleFileUpload(posterImageFile);
                movieDto.setPosterUrl(uploadedPath);
            } catch (Exception e) {
                bindingResult.rejectValue("posterUrl", "error.movieDto", e.getMessage());
            }
        }
        validateMediaUrls(movieDto, bindingResult);
        if (bindingResult.hasErrors()) {
            populateFormDependencies(model);
            return "admin/add-movie";
        }

        try {
            Movie movie = movieService.createMovie(movieDto);
            redirectAttributes.addFlashAttribute("successMessage", "Movie '" + movie.getTitle() + "' added successfully!");
            return "redirect:/admin/movies";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormDependencies(model);
            return "admin/add-movie";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditMovieForm(@PathVariable("id") Long movieId, Model model) {
        Movie movie = movieService.getMovieById(movieId);

        MovieDto movieDto = MovieDto.builder()
                .id(movie.getId())
                .title(movie.getTitle())
                .description(movie.getDescription())
                .durationMinutes(movie.getDurationMinutes())
                .releaseDate(movie.getReleaseDate())
                .languageId(movie.getLanguage().getId())
                .certificate(movie.getCertificate())
                .posterUrl(movie.getPosterUrl())
                .trailerUrl(movie.getTrailerUrl())
                .director(movie.getDirector())
                .castMembers(movie.getCastMembers())
                .status(movie.getStatus())
                .genreIds(movie.getGenres().stream().map(Genre::getId).collect(Collectors.toSet()))
                .build();

        populateFormDependencies(model);
        model.addAttribute("movieDto", movieDto);
        return "admin/edit-movie";
    }

    @PostMapping("/{id}/edit")
    public String processEditMovie(@PathVariable("id") Long movieId,
                                   @Valid @ModelAttribute("movieDto") MovieDto movieDto,
                                   BindingResult bindingResult,
                                   @RequestParam(value = "posterImageFile", required = false) MultipartFile posterImageFile,
                                   Model model,
                                   RedirectAttributes redirectAttributes) {
        if (posterImageFile != null && !posterImageFile.isEmpty()) {
            try {
                String uploadedPath = handleFileUpload(posterImageFile);
                movieDto.setPosterUrl(uploadedPath);
            } catch (Exception e) {
                bindingResult.rejectValue("posterUrl", "error.movieDto", e.getMessage());
            }
        }
        validateMediaUrls(movieDto, bindingResult);
        if (bindingResult.hasErrors()) {
            populateFormDependencies(model);
            return "admin/edit-movie";
        }

        try {
            movieService.updateMovie(movieId, movieDto);
            redirectAttributes.addFlashAttribute("successMessage", "Movie updated successfully!");
            return "redirect:/admin/movies";
        } catch (Exception ex) {
            model.addAttribute("errorMessage", ex.getMessage());
            populateFormDependencies(model);
            return "admin/edit-movie";
        }
    }

    @PostMapping("/{id}/delete")
    public String deleteMovie(@PathVariable("id") Long movieId, RedirectAttributes redirectAttributes) {
        movieService.deleteMovie(movieId);
        redirectAttributes.addFlashAttribute("successMessage", "Movie marked as INACTIVE.");
        return "redirect:/admin/movies";
    }

    private String handleFileUpload(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;
        }
        try {
            String uploadDir = this.uploadDir + "/posters";
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }
            String originalFilename = file.getOriginalFilename();
            String cleanName = (originalFilename != null && !originalFilename.isEmpty())
                    ? originalFilename.replaceAll("[^a-zA-Z0-9._-]", "_")
                    : "poster.jpg";
            String uniqueFilename = System.currentTimeMillis() + "_" + cleanName;
            Path filePath = uploadPath.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/posters/" + uniqueFilename;
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload image file: " + e.getMessage());
        }
    }

    private void validateMediaUrls(MovieDto movieDto, BindingResult bindingResult) {
        if (movieDto.getPosterUrl() != null) {
            String p = movieDto.getPosterUrl().trim();
            if (p.startsWith("data:image")) {
                bindingResult.rejectValue("posterUrl", "error.movieDto", "Please use a direct web image link (e.g. https://.../poster.jpg). Base64 data image URLs from Google Images are not supported.");
            } else if (p.length() > 3900) {
                bindingResult.rejectValue("posterUrl", "error.movieDto", "Poster URL is too long (maximum 4000 characters). Please provide a standard web image URL.");
            }
        }
        if (movieDto.getTrailerUrl() != null) {
            String t = movieDto.getTrailerUrl().trim();
            if (t.length() > 3900) {
                bindingResult.rejectValue("trailerUrl", "error.movieDto", "Trailer URL is too long (maximum 4000 characters).");
            }
        }
    }

    private void populateFormDependencies(Model model) {
        model.addAttribute("languages", masterDataService.getAllLanguages());
        model.addAttribute("genres", masterDataService.getAllGenres());
        model.addAttribute("statuses", MovieStatus.values());
        model.addAttribute("certificates", CertificateType.values());
    }
}
