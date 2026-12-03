package com.researchpaper.service.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "research_papers")
public class ResearchPaper {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 500)
    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String abstractText;

    @Size(max = 255)
    private String authors;

    @Min(1900)
    @Max(2100)
    private Integer publicationYear;

    @Size(max = 255)
    private String doi;

    @JsonIgnore
    @ManyToMany
    @JoinTable(
            name = "paper_citations",
            joinColumns = @JoinColumn(name = "citing_paper_id"),
            inverseJoinColumns = @JoinColumn(name = "cited_paper_id")
    )
    private Set<ResearchPaper> citedPapers = new HashSet<>();

    public ResearchPaper() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public void setAbstractText(String abstractText) {
        this.abstractText = abstractText;
    }

    public String getAuthors() {
        return authors;
    }

    public void setAuthors(String authors) {
        this.authors = authors;
    }

    public Integer getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(Integer publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getDoi() {
        return doi;
    }

    public void setDoi(String doi) {
        this.doi = doi;
    }

    public Set<ResearchPaper> getCitedPapers() {
        return citedPapers;
    }

    public void setCitedPapers(Set<ResearchPaper> citedPapers) {
        this.citedPapers = citedPapers;
    }
}