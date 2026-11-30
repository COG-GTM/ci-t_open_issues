package com.ciandt.techgallery.persistence.dao.impl;

import com.googlecode.objectify.Objectify;
import com.googlecode.objectify.Ref;
import com.googlecode.objectify.cmd.Query;

import com.ciandt.techgallery.ofy.OfyService;
import com.ciandt.techgallery.persistence.dao.SkillDAO;
import com.ciandt.techgallery.persistence.model.Skill;
import com.ciandt.techgallery.persistence.model.TechGalleryUser;
import com.ciandt.techgallery.persistence.model.Technology;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * SkillDAOImpl methods implementation.
 *
 * @author Felipe Goncalves de Castro
 *
 */
public class SkillDAOImpl extends GenericDAOImpl<Skill, Long> implements SkillDAO {

  /*
   * Attributes --------------------------------------------
   */
  private static SkillDAOImpl instance;

  /** Datastore limit on the values of one IN filter. */
  private static final int MAX_IN_FILTER_VALUES = 30;

  /*
   * Constructors --------------------------------------------
   */
  private SkillDAOImpl() {}

  /**
   * Singleton method for the DAO.
   *
   * @author <a href="mailto:joaom@ciandt.com"> João Felipe de Medeiros Moreira </a>
   * @since 08/10/2015
   *
   * @return SkillDAOImpl instance.
   */
  public static SkillDAOImpl getInstance() {
    if (instance == null) {
      instance = new SkillDAOImpl();
    }
    return instance;
  }

  /*
   * Methods --------------------------------------------
   */
  @Override
  public Skill findByUserAndTechnology(TechGalleryUser user, Technology technology) {
    final Objectify objectify = OfyService.ofy();
    final Skill entity =
        objectify.load().type(Skill.class).filter(Skill.TECH_GALLERY_USER, Ref.create(user))
            .filter("technology", Ref.create(technology)).filter(Skill.ACTIVE, Boolean.TRUE).first()
            .now();

    return entity;
  }

  @Override
  public List<Skill> findAllActivesByTechnologyAndUsers(Technology technology,
      Collection<TechGalleryUser> users) {
    final Objectify objectify = OfyService.ofy();
    final List<Ref<TechGalleryUser>> userRefs = new ArrayList<Ref<TechGalleryUser>>();
    for (final TechGalleryUser user : users) {
      if (user != null) {
        userRefs.add(Ref.create(user));
      }
    }
    final List<Skill> skills = new ArrayList<Skill>();
    for (int i = 0; i < userRefs.size(); i += MAX_IN_FILTER_VALUES) {
      final List<Ref<TechGalleryUser>> chunk =
          userRefs.subList(i, Math.min(i + MAX_IN_FILTER_VALUES, userRefs.size()));
      final Query<Skill> query = objectify.load().type(Skill.class)
          .filter("technology", Ref.create(technology)).filter(Skill.ACTIVE, Boolean.TRUE);
      skills.addAll(chunk.size() == 1 ? query.filter(Skill.TECH_GALLERY_USER, chunk.get(0)).list()
          : query.filter(Skill.TECH_GALLERY_USER + " in", chunk).list());
    }
    return skills;
  }

}
